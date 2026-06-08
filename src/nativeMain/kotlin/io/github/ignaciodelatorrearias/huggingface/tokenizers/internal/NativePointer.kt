package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun getAddress(nativePointer: NativePointer?): Long {
    return (nativePointer!!.ptr as COpaquePointer).toLong()
}