package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import com.squareup.wire.Message
import com.squareup.wire.ProtoAdapter
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizers_proto_h.lib_tokenizers_free_buffer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.*
import java.lang.foreign.*

internal fun throwErrors(status: Int, outPtr: MemorySegment, outLen: Long) {
    var callStatus = CallStatus.fromValue(status)
    var details: String = ""
    if (status > 0) {
        val resultBytes = outPtr.reinterpret(outLen)
            .toArray(ValueLayout.JAVA_BYTE)
        details = Error.ADAPTER.decode(resultBytes).details
        lib_tokenizers_free_buffer(outPtr, outLen)
    }
    when (callStatus) {
        CallStatus.OK -> return
        CallStatus.DECODE_ERROR -> throw IllegalStateException("Decode error")
        CallStatus.INVALID_ARGUMENTS_DETAILS,
        CallStatus.INVALID_ARGUMENTS -> throw IllegalArgumentException(details)
        CallStatus.UNKNOWN_ENUM_VALUE -> throw IndexOutOfBoundsException()
        CallStatus.EMPTY_PARAMS -> throw IllegalArgumentException("A required field is not present")
        else -> throw IndexOutOfBoundsException("Unknown Status: $status, Details?: $details")
    }
}

internal typealias CreateNewArgsResult = (MemorySegment, MemorySegment, Long, MemorySegment, MemorySegment) -> Int

internal fun <I : Message<I, Nothing>> createNewArgsResult(
    input: I,
    func: CreateNewArgsResult,
): MemorySegment {
    val buf = input.encode()
    lateinit var result: MemorySegment
    Arena.ofConfined().use { arena ->
        val nativeBuf = arena.allocate(buf.size.toLong())
        nativeBuf.copyFrom(MemorySegment.ofArray(buf))
        val outInstance = arena.allocate(ValueLayout.ADDRESS)
        val outPtr = arena.allocate(ValueLayout.ADDRESS)
        val outLen = arena.allocate(ValueLayout.JAVA_LONG)
        val status = func(
            outInstance,
            nativeBuf,
            buf.size.toLong(),
            outPtr,
            outLen
        )
        val resultAddress = outPtr.get(ValueLayout.ADDRESS, 0)
        val resultLen = outLen.get(ValueLayout.JAVA_LONG, 0)
        throwErrors(status,resultAddress,resultLen)
        result = outInstance.get(ValueLayout.ADDRESS, 0)
    }
    return result
}

internal typealias MethodArgsResultType = (MemorySegment, MemorySegment, Long, MemorySegment, MemorySegment) -> Int

internal fun <I : Message<I, Nothing>, O : Message<O, Nothing>> methodArgsResult(
    ptr: NativePointer?,
    input: I,
    outputAdapter: ProtoAdapter<O>,
    func: MethodArgsResultType,
): O {
    val buf = input.encode()
    lateinit var result: O
    Arena.ofConfined().use { arena ->
        val nativeBuf = arena.allocate(buf.size.toLong())
        nativeBuf.copyFrom(MemorySegment.ofArray(buf))
        val outPtr = arena.allocate(ValueLayout.ADDRESS)
        val outLen = arena.allocate(ValueLayout.JAVA_LONG)
        val status = func(
            ptr!!.ptr as MemorySegment,
            nativeBuf,
            buf.size.toLong(),
            outPtr,
            outLen
        )
        val resultAddress = outPtr.get(ValueLayout.ADDRESS, 0)
        val resultLen = outLen.get(ValueLayout.JAVA_LONG, 0)
        throwErrors(status,resultAddress,resultLen)
        val resultBytes = resultAddress.reinterpret(resultLen)
            .toArray(ValueLayout.JAVA_BYTE)
        result = outputAdapter.decode(resultBytes)
        lib_tokenizers_free_buffer(resultAddress, resultLen)
    }
    return result
}

internal fun <I : Message<I, Nothing>> methodArgsResult(
    ptr: NativePointer?,
    input: I,
    func: MethodArgsResultType,
) {
    val buf = input.encode()
    Arena.ofConfined().use { arena ->
        val nativeBuf = arena.allocate(buf.size.toLong())
        nativeBuf.copyFrom(MemorySegment.ofArray(buf))
        val outPtr = arena.allocate(ValueLayout.ADDRESS)
        val outLen = arena.allocate(ValueLayout.JAVA_LONG)
        val status = func(
            ptr!!.ptr as MemorySegment,
            nativeBuf,
            buf.size.toLong(),
            outPtr,
            outLen
        )
        val resultAddress = outPtr.get(ValueLayout.ADDRESS, 0)
        val resultLen = outLen.get(ValueLayout.JAVA_LONG, 0)
        throwErrors(status,resultAddress,resultLen)
    }
}