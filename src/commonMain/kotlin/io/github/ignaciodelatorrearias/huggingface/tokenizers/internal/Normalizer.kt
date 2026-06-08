package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.*

internal expect fun newNormalizerWrapper(normalizerWrapper: NormalizerWrapper): NativePointer
internal expect fun normalize(ptr: NativePointer?, normalizeParams: NormalizeParams)
internal expect fun freeNormalizerWrapper(ptr: NativePointer)