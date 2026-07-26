package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizerWrapper

internal expect fun newNormalizerWrapper(normalizerWrapper: NormalizerWrapper): NativePointer
internal expect fun normalize(ptr: NativePointer?, normalizeParams: NormalizeParams)
internal expect fun freeNormalizerWrapper(ptr: NativePointer)