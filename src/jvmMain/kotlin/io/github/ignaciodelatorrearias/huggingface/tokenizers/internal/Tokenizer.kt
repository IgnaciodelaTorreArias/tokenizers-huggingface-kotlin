package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*
import java.lang.foreign.MemorySegment

internal actual fun tokenizerFromFile(tokenizerFromFile: TokenizerFromFile): NativePointer {
    ensureLoaded
    return NativePointer(createNewArgsResult(
        tokenizerFromFile,
        tokenizers_proto_h::lib_tokenizers_tokenizer_from_file
    ))
}

internal actual fun encode(ptr: NativePointer?, encodeParams: EncodeParams): EncodeResult {
    ensureLoaded
    return methodArgsResult(
        ptr,
        encodeParams,
        EncodeResult.ADAPTER,
        tokenizers_proto_h::lib_tokenizers_encode
    )
}

internal actual fun decode(ptr: NativePointer?, decodeParams: DecodeParams): DecodeResult {
    ensureLoaded
    return methodArgsResult(
        ptr,
        decodeParams,
        DecodeResult.ADAPTER,
        tokenizers_proto_h::lib_tokenizers_decode
    )
}

internal actual fun setEncodeSpecialTokens(ptr: NativePointer?, setEncodeSpecialTokensParams: SetEncodeSpecialTokensParams) {
    ensureLoaded
    methodArgsResult(
        ptr,
        setEncodeSpecialTokensParams,
        tokenizers_proto_h::lib_tokenizers_set_encode_special_tokens
    )
}

internal actual fun addTokens(ptr: NativePointer?, addTokenParams: AddTokenParams) {
    ensureLoaded
    methodArgsResult(
        ptr,
        addTokenParams,
        tokenizers_proto_h::lib_tokenizers_add_tokens
    )
}

internal actual fun tokenizerFromTrain(tokenizerFromTrain: TokenizerFromTrain): NativePointer {
    ensureLoaded
    return NativePointer(createNewArgsResult(
        tokenizerFromTrain,
        tokenizers_proto_h::lib_tokenizers_tokenizer_from_train
    ))
}

internal actual fun freeTokenizer(ptr: NativePointer) {
    ensureLoaded
    tokenizers_proto_h.lib_tokenizers_free_tokenizer(ptr.ptr as MemorySegment)
}