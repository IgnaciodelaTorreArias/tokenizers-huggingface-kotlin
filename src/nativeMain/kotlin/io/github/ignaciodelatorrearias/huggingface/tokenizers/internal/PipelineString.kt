package io.github.ignaciodelatorrearias.huggingface.tokenizers.internal

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_new_pipeline_string
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_get_splits
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.cinterop.lib_tokenizers_free_pipeline_string
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.*

import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun newPipelineString(pipelineStringParams: PipelineStringParams): NativePointer {
    return NativePointer(createNewArgsResult(
        pipelineStringParams,
        ::lib_tokenizers_new_pipeline_string as CreateNewArgsResultType
    ))
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun getSplit(ptr: NativePointer?, splitParams: SplitParams): SplitResult {
    return methodArgsResult(
        ptr,
        splitParams,
        SplitResult.ADAPTER,
        ::lib_tokenizers_get_splits as MethodArgsResultType
    )
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun freePipelineString(ptr: NativePointer) {
    lib_tokenizers_free_pipeline_string((ptr.ptr as COpaquePointer).reinterpret())
}