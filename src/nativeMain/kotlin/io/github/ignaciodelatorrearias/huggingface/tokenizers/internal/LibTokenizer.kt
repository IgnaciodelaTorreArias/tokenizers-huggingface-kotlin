package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.FerrusNexus
import io.github.ignaciodelatorrearias.ferrusnexus.executablePath
import io.github.ignaciodelatorrearias.huggingface.tokenizers.errors.throwErrors
import kotlinx.cinterop.ExperimentalForeignApi
import kotlin.experimental.ExperimentalNativeApi
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.Error as LibError

@OptIn(ExperimentalForeignApi::class, ExperimentalNativeApi::class)
val libTokenizer by lazy {
    val name = when (Platform.osFamily) {
        OsFamily.UNKNOWN -> throw Error("Unknown Platform")
        OsFamily.MACOSX -> throw Error("Unsupported Platform")
        OsFamily.IOS -> throw Error("Unsupported Platform")
        OsFamily.LINUX -> "libtokenizers_proto.so"
        OsFamily.WINDOWS -> "tokenizers_proto.dll"
        OsFamily.ANDROID -> throw Error("Unsupported Platform")
        OsFamily.WASM -> throw Error("Unsupported Platform")
        OsFamily.TVOS -> throw Error("Unsupported Platform")
        OsFamily.WATCHOS -> throw Error("Unsupported Platform")
    }
    FerrusNexus(
        executablePath / name,
        LibError.ADAPTER,
        ::throwErrors,
        "lib_tokenizers_free_buffer"
    )
}