package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.*

internal expect fun newPreTokenizerWrapper(preTokenizerWrapper: PreTokenizerWrapper): NativePointer
internal expect fun preTokenize(ptr: NativePointer?, preTokenizeParams: PreTokenizeParams)
internal expect fun freePreTokenizerWrapper(ptr: NativePointer)