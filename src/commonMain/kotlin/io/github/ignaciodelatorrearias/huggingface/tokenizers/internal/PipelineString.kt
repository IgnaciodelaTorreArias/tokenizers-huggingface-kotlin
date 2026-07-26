package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.PipelineStringParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.SplitParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.SplitResult

internal expect fun newPipelineString(pipelineStringParams: PipelineStringParams): NativePointer
internal expect fun getSplit(ptr: NativePointer?, splitParams: SplitParams): SplitResult
internal expect fun freePipelineString(ptr: NativePointer)