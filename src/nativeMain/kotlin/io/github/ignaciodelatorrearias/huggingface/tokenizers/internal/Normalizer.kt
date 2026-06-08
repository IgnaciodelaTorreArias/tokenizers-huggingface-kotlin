package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_new_normalizer_wrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_normalize
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_free_normalizer_wrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.*

import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun newNormalizerWrapper(normalizerWrapper: NormalizerWrapper): NativePointer {
    return NativePointer(createNewArgsResult(
        normalizerWrapper,
        ::lib_tokenizers_new_normalizer_wrapper as CreateNewArgsResultType
    ))
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun normalize(ptr: NativePointer?, normalizeParams: NormalizeParams) {
    methodArgsResult(
        ptr,
        normalizeParams,
        ::lib_tokenizers_normalize as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun freeNormalizerWrapper(ptr: NativePointer) {
    lib_tokenizers_free_normalizer_wrapper((ptr.ptr as COpaquePointer).reinterpret())
}