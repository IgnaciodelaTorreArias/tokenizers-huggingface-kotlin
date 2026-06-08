package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.*

internal expect fun newPipelineString(pipelineStringParams: PipelineStringParams): NativePointer
internal expect fun getSplit(ptr: NativePointer?, splitParams: SplitParams): SplitResult
internal expect fun freePipelineString(ptr: NativePointer)