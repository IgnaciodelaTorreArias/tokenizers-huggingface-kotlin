package io.github.ignaciodelatorrearias.huggingface.tokenizers

import io.github.ignaciodelatorrearias.ferrusnexus.ForeignInstance
import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.freePipelineString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.getSplit
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.newPipelineString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.PipelineStringParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pipelinestring.SplitParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pipelinestring.OffsetReferential
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pipelinestring.OffsetType
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.Offsets

/**
 * A string passed to represent transformations done by: [io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers.Normalizer.normalize] and <see cref="PreTokenizers.PreTokenizer.PreTokenize(PipelineString)"/>
 */
class PipelineString : ForeignInstance {
    constructor(original: String) : super() {
        instancePtr = newPipelineString(PipelineStringParams(original))
    }

    /**
     * Use this method to see the current state of the [PipelineString] after transformations
     * @return A collection of splits (string, (UInt64, UInt64)?), each of them being a slice of the original string
     */
    fun getSplits(offsetReferential: OffsetReferential, offsetType: OffsetType, includeOffsets: Boolean):
            List<Pair<String, Offsets?>> {
        val splits = getSplit(
            instancePtr, SplitParams(
                offsetReferential,
                offsetType,
                includeOffsets
            )
        )
        if (includeOffsets)
            return splits.tokens.zip(splits.offsets)
        return splits.tokens.map { Pair(it, null) }
    }

    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freePipelineString
    }
}