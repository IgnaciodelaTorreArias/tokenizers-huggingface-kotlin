package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.*
import java.lang.foreign.MemorySegment

internal actual fun newPreTokenizerWrapper(preTokenizerWrapper: PreTokenizerWrapper): NativePointer {
    ensureLoaded
    return NativePointer(createNewArgsResult(
        preTokenizerWrapper,
        tokenizers_proto_h::lib_tokenizers_new_pre_tokenizer_wrapper
    ))
}

internal actual fun preTokenize(ptr: NativePointer?, preTokenizeParams: PreTokenizeParams) {
    ensureLoaded
    methodArgsResult(
        ptr,
        preTokenizeParams,
        tokenizers_proto_h::lib_tokenizers_pre_tokenize
    )
}

internal actual fun freePreTokenizerWrapper(ptr: NativePointer) {
    ensureLoaded
    tokenizers_proto_h.lib_tokenizers_free_pre_tokenizer_wrapper(ptr.ptr as MemorySegment)
}