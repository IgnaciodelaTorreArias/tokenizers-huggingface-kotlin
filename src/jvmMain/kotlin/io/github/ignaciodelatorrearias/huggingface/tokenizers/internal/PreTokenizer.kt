package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.PreTokenizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.PreTokenizerWrapper

internal actual fun newPreTokenizerWrapper(preTokenizerWrapper: PreTokenizerWrapper): NativePointer =
    libTokenizer.createNewArgsResult(
        preTokenizerWrapper,
        tokenizers_proto_h::lib_tokenizers_new_pre_tokenizer_wrapper
    )

internal actual fun preTokenize(ptr: NativePointer?, preTokenizeParams: PreTokenizeParams) =
    libTokenizer.methodArgsResult(
        ptr,
        preTokenizeParams,
        tokenizers_proto_h::lib_tokenizers_pre_tokenize
    )

internal actual fun freePreTokenizerWrapper(ptr: NativePointer) =
    libTokenizer.freeInstance(ptr, tokenizers_proto_h::lib_tokenizers_free_pre_tokenizer_wrapper)
