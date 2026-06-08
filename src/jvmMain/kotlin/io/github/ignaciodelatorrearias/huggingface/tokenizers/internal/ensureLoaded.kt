package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import com.fizzed.jne.JNE

val ensureLoaded by lazy {
    JNE.loadLibrary("tokenizers_proto")
}