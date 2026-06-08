package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_new_pre_tokenizer_wrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_pre_tokenize
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_free_pre_tokenizer_wrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.*

import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun newPreTokenizerWrapper(preTokenizerWrapper: PreTokenizerWrapper): NativePointer {
    return NativePointer(createNewArgsResult(
        preTokenizerWrapper,
        ::lib_tokenizers_new_pre_tokenizer_wrapper as CreateNewArgsResultType
    ))
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun preTokenize(ptr: NativePointer?, preTokenizeParams: PreTokenizeParams) {
    methodArgsResult(
        ptr,
        preTokenizeParams,
        ::lib_tokenizers_pre_tokenize as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun freePreTokenizerWrapper(ptr: NativePointer) {
    lib_tokenizers_free_pre_tokenizer_wrapper((ptr.ptr as COpaquePointer).reinterpret())
}