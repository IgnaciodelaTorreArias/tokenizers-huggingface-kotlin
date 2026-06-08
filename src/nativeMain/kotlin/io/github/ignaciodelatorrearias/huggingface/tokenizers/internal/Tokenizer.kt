package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*

import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun tokenizerFromFile(tokenizerFromFile: TokenizerFromFile): NativePointer {
    return NativePointer(createNewArgsResult(
        tokenizerFromFile,
            ::lib_tokenizers_tokenizer_from_file as CreateNewArgsResultType
    ))
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun encode(ptr: NativePointer?, encodeParams: EncodeParams): EncodeResult {
    return methodArgsResult(
        ptr,
        encodeParams,
        EncodeResult.ADAPTER,
        ::lib_tokenizers_encode as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun decode(ptr: NativePointer?, decodeParams: DecodeParams): DecodeResult {
    return methodArgsResult(
        ptr,
        decodeParams,
        DecodeResult.ADAPTER,
        ::lib_tokenizers_decode as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun setEncodeSpecialTokens(ptr: NativePointer?, setEncodeSpecialTokensParams: SetEncodeSpecialTokensParams) {
    methodArgsResult(
        ptr,
        setEncodeSpecialTokensParams,
        ::lib_tokenizers_set_encode_special_tokens as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun addTokens(ptr: NativePointer?, addTokenParams: AddTokenParams) {
    methodArgsResult(
        ptr,
        addTokenParams,
        ::lib_tokenizers_add_tokens as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun tokenizerFromTrain(tokenizerFromTrain: TokenizerFromTrain): NativePointer {
    return NativePointer(createNewArgsResult(
        tokenizerFromTrain,
        ::lib_tokenizers_tokenizer_from_file as CreateNewArgsResultType
    ))
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun freeTokenizer(ptr: NativePointer) {
    val p: ULong = (ptr.ptr as COpaquePointer).toLong().toULong()
    lib_tokenizers_free_tokenizer((ptr.ptr as COpaquePointer).reinterpret())
}