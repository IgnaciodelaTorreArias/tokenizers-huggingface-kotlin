package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.FerrusNexus
import io.github.ignaciodelatorrearias.huggingface.tokenizers.errors.throwErrors
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.Error

val libTokenizer by lazy {
    FerrusNexus(
        "tokenizers_proto",
        Error.ADAPTER,
        ::throwErrors,
        tokenizers_proto_h::lib_tokenizers_free_buffer
    )
}