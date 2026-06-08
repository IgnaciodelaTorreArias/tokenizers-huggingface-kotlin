package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.*
import java.lang.foreign.MemorySegment

internal actual fun newNormalizerWrapper(normalizerWrapper: NormalizerWrapper): NativePointer {
    ensureLoaded
    return NativePointer(createNewArgsResult(
        normalizerWrapper,
        tokenizers_proto_h::lib_tokenizers_new_normalizer_wrapper
    ))
}

internal actual fun normalize(ptr: NativePointer?, normalizeParams: NormalizeParams) {
    ensureLoaded
    methodArgsResult(
        ptr,
        normalizeParams,
        tokenizers_proto_h::lib_tokenizers_normalize
    )
}

internal actual fun freeNormalizerWrapper(ptr: NativePointer) {
    ensureLoaded
    tokenizers_proto_h.lib_tokenizers_free_normalizer_wrapper(ptr.ptr as MemorySegment)
}