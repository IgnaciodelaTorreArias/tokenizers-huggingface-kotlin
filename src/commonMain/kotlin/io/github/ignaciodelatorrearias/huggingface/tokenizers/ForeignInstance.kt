package io.github.ignaciodelatorrearias.huggingface.tokenizers

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.NativePointer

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

//class A : ForeignInstance() {
//    override fun freeFunc(): (NativePointer) -> Unit {
//        return ::freeTokenizer
//    }
//}