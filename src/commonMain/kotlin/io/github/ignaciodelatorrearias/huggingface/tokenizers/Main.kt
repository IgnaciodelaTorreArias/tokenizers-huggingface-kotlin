package io.github.ignaciodelatorrearias.huggingface.tokenizers

import io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers.Lowercase
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pipelinestring.OffsetReferential
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pipelinestring.OffsetType

fun main() {
    Lowercase().use { normalizer ->
        PipelineString("Hello").use { pipelineString ->
            println("Hello")
            normalizer.normalize(pipelineString)
            println(pipelineString.getSplits(OffsetReferential.ORIGINAL, OffsetType.CHAR, true))
        }
    }
}