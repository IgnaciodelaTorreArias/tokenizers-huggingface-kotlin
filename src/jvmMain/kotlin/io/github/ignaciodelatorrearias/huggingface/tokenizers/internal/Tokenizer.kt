package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*

internal actual fun tokenizerFromFile(tokenizerFromFile: TokenizerFromFile): NativePointer =
    libTokenizer.createNewArgsResult(
        tokenizerFromFile,
        tokenizers_proto_h::lib_tokenizers_tokenizer_from_file
    )

internal actual fun encode(ptr: NativePointer?, encodeParams: EncodeParams): EncodeResult =
    libTokenizer.methodArgsResult(
        ptr,
        encodeParams,
        EncodeResult.ADAPTER,
        tokenizers_proto_h::lib_tokenizers_encode
    )

internal actual fun decode(ptr: NativePointer?, decodeParams: DecodeParams): DecodeResult =
    libTokenizer.methodArgsResult(
        ptr,
        decodeParams,
        DecodeResult.ADAPTER,
        tokenizers_proto_h::lib_tokenizers_decode
    )

internal actual fun setEncodeSpecialTokens(
    ptr: NativePointer?,
    setEncodeSpecialTokensParams: SetEncodeSpecialTokensParams
) =
    libTokenizer.methodArgsResult(
        ptr,
        setEncodeSpecialTokensParams,
        tokenizers_proto_h::lib_tokenizers_set_encode_special_tokens
    )

internal actual fun addTokens(ptr: NativePointer?, addTokenParams: AddTokenParams) =
    libTokenizer.methodArgsResult(
        ptr,
        addTokenParams,
        tokenizers_proto_h::lib_tokenizers_add_tokens
    )

internal actual fun tokenizerFromTrain(tokenizerFromTrain: TokenizerFromTrain): NativePointer =
    libTokenizer.createNewArgsResult(
        tokenizerFromTrain,
        tokenizers_proto_h::lib_tokenizers_tokenizer_from_train
    )

internal actual fun freeTokenizer(ptr: NativePointer) =
    libTokenizer.freeInstance(ptr, tokenizers_proto_h::lib_tokenizers_free_tokenizer)
