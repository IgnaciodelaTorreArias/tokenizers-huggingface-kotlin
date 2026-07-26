package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.PipelineStringParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.SplitParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.SplitResult

internal actual fun newPipelineString(pipelineStringParams: PipelineStringParams): NativePointer =
    libTokenizer.createNewArgsResult(
        pipelineStringParams,
        "lib_tokenizers_new_pipeline_string"
    )

internal actual fun getSplit(ptr: NativePointer?, splitParams: SplitParams): SplitResult =
    libTokenizer.methodArgsResult(
        ptr,
        splitParams,
        SplitResult.ADAPTER,
        "lib_tokenizers_get_splits"
    )

internal actual fun freePipelineString(ptr: NativePointer) =
    libTokenizer.freeInstance(ptr, "lib_tokenizers_free_pipeline_string")
