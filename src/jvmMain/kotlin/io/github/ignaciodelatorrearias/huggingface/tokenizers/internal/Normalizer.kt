package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizerWrapper

internal actual fun newNormalizerWrapper(normalizerWrapper: NormalizerWrapper): NativePointer =
    libTokenizer.createNewArgsResult(
        normalizerWrapper,
        tokenizers_proto_h::lib_tokenizers_new_normalizer_wrapper
    )

internal actual fun normalize(ptr: NativePointer?, normalizeParams: NormalizeParams) =
    libTokenizer.methodArgsResult(
        ptr,
        normalizeParams,
        tokenizers_proto_h::lib_tokenizers_normalize
    )

internal actual fun freeNormalizerWrapper(ptr: NativePointer) =
    libTokenizer.freeInstance(ptr, tokenizers_proto_h::lib_tokenizers_free_normalizer_wrapper)
