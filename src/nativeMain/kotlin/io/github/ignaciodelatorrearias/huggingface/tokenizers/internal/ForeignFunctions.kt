package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import com.squareup.wire.Message
import com.squareup.wire.ProtoAdapter
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.*
import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun throwErrors(status: Int, outPtr: CPointer<UByteVar>?, outLen: size_t){
    var callStatus = CallStatus.fromValue(status)
    var details: String = ""
    if (status > 0) {
        val resultBytes = outPtr!!.readBytes(outLen.toInt())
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

@OptIn(ExperimentalForeignApi::class)
internal typealias CreateNewArgsResultType = (CValuesRef<CPointerVarOf<COpaquePointer>>?,
                                              CValuesRef<UByteVar>?,
                                              ULong,
                                              CValuesRef<CPointerVarOf<CPointer<UByteVar>>>?,
                                              CValuesRef<ULongVar>?) -> Int

@OptIn(ExperimentalForeignApi::class)
internal fun <I : Message<I, Nothing>> createNewArgsResult(
    input: I,
    func: CreateNewArgsResultType,
): COpaquePointer {
    val buffer = input.encode()
    lateinit var result: COpaquePointer
    buffer.usePinned { buf ->
        memScoped {
            val outInstance = alloc<COpaquePointerVar>()
            val outPtr = alloc<CPointerVar<UByteVar>>()
            val outLen = alloc<size_tVar>()
            val status = func(
                outInstance.ptr.reinterpret(),
                buf.addressOf(0).reinterpret(),
                buffer.size.convert(),
                outPtr.ptr,
                outLen.ptr
            )
            throwErrors(status, outPtr.value, outLen.value)
            result = outInstance.value!!
        }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
internal typealias MethodArgsResultType = (CValuesRef<COpaque>?,
                                           CValuesRef<UByteVar>?,
                                           ULong,
                                           CValuesRef<CPointerVarOf<CPointer<UByteVar>>>?,
                                           CValuesRef<ULongVar>?) -> Int

@OptIn(ExperimentalForeignApi::class)
internal fun <I : Message<I, Nothing>, O : Message<O, Nothing>> methodArgsResult(
    ptr: NativePointer?,
    input: I,
    outputAdapter: ProtoAdapter<O>,
    func: MethodArgsResultType,
): O {
    val buffer = input.encode()
    lateinit var result: O
    buffer.usePinned { buf ->
        memScoped {
            val outPtr = alloc<CPointerVar<UByteVar>>()
            val outLen = alloc<size_tVar>()
            val status = func(
                (ptr!!.ptr as COpaquePointer).reinterpret(),
                buf.addressOf(0).reinterpret(),
                buffer.size.convert(),
                outPtr.ptr,
                outLen.ptr
            )
            val resultPtr = outPtr.value
            val resultLen = outLen.value
            throwErrors(status, resultPtr, resultLen)
            result = outputAdapter.decode(resultPtr!!.readBytes(resultLen.toInt()))
            lib_tokenizers_free_buffer(resultPtr, resultLen)
        }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
internal fun <I : Message<I, Nothing>> methodArgsResult(
    ptr: NativePointer?,
    input: I,
    func: MethodArgsResultType,
) {
    val buffer = input.encode()
    buffer.usePinned { buf ->
        memScoped {
            val outPtr = alloc<CPointerVar<UByteVar>>()
            val outLen = alloc<size_tVar>()
            val status = func(
                (ptr!!.ptr as COpaquePointer).reinterpret(),
                buf.addressOf(0).reinterpret(),
                buffer.size.convert(),
                outPtr.ptr,
                outLen.ptr
            )
            throwErrors(status, outPtr.value, outLen.value)
        }
    }
}