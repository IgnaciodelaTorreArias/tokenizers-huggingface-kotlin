package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.*
import java.lang.foreign.MemorySegment

internal actual fun newPipelineString(pipelineStringParams: PipelineStringParams): NativePointer {
    ensureLoaded
    return NativePointer(createNewArgsResult(
        pipelineStringParams,
        tokenizers_proto_h::lib_tokenizers_new_pipeline_string
    ))
}

internal actual fun getSplit(ptr: NativePointer?, splitParams: SplitParams): SplitResult {
    ensureLoaded
    return methodArgsResult(
        ptr,
        splitParams,
        SplitResult.ADAPTER,
        tokenizers_proto_h::lib_tokenizers_get_splits
    )
}

internal actual fun freePipelineString(ptr: NativePointer) {
    ensureLoaded
    tokenizers_proto_h.lib_tokenizers_free_pipeline_string(ptr.ptr as MemorySegment)
}