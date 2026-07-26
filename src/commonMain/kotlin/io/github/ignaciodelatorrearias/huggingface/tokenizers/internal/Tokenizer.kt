package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*

internal expect fun tokenizerFromFile(tokenizerFromFile: TokenizerFromFile): NativePointer
internal expect fun encode(ptr: NativePointer?, encodeParams: EncodeParams): EncodeResult
internal expect fun decode(ptr: NativePointer?, decodeParams: DecodeParams): DecodeResult
internal expect fun setEncodeSpecialTokens(
    ptr: NativePointer?,
    setEncodeSpecialTokensParams: SetEncodeSpecialTokensParams
)

internal expect fun addTokens(ptr: NativePointer?, addTokenParams: AddTokenParams)
internal expect fun tokenizerFromTrain(tokenizerFromTrain: TokenizerFromTrain): NativePointer
internal expect fun freeTokenizer(ptr: NativePointer)