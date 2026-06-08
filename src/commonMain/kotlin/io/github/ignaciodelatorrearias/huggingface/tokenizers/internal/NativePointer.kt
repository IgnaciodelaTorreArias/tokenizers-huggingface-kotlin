package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

internal class NativePointer(internal var ptr: Any)

internal expect fun getAddress(nativePointer: NativePointer?): Long