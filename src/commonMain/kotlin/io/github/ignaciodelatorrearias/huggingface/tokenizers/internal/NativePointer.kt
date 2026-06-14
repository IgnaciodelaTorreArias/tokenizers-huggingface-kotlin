package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

internal class NativePointer(internal var ptr: Any)

internal expect fun getAddress(nativePointer: NativePointer?): Long

abstract class ForeignInstance : AutoCloseable {
    internal var instancePtr: NativePointer? = null
    internal abstract fun freeFunc(): (NativePointer) -> Unit
    override fun close() {
        instancePtr?.let {
            freeFunc()(it)
            instancePtr = null
        }
    }
}