package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import java.lang.foreign.MemorySegment

internal actual fun getAddress(nativePointer: NativePointer?): Long {
    return (nativePointer!!.ptr as MemorySegment).address()
}