package io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers

import io.github.ignaciodelatorrearias.huggingface.tokenizers.ForeignInstance
import io.github.ignaciodelatorrearias.huggingface.tokenizers.PipelineString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizerWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.BertNormalizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfd as NNfd
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfkd as NNfkd
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfc as NNfc
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfkc as NNfkc
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nmt as NNmt
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.StripNormalizer as SN
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.StripAccents as SA
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.Sequence as SQ
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Lowercase as LC
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Prepend as P
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.Replace as R
import okio.ByteString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Precompiled as PC
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.ByteLevel as BL

/**
 * Represents a normalizer, this is the base class for all normalizers.
 * A Normalizer standardizes an input string before it is tokenized.
 */
abstract class Normalizer: ForeignInstance {
    constructor(normalizerWrapper: NormalizerWrapper): super() {
        instancePtr = newNormalizerWrapper(normalizerWrapper)
    }
    /**
     * Splits the given [io.github.ignaciodelatorrearias.huggingface.tokenizers.PipelineString] in multiple substrings, keeping track of the offsets of said substrings.
     */
    fun normalize(pipelineString: PipelineString) {
        normalize(instancePtr, NormalizeParams(getAddress(pipelineString.instancePtr)))
    }
    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freeNormalizerWrapper
    }
}
/**
 * Takes care of normalizing raw text before giving it to a Bert model.
 * This includes cleaning the text, handling accents, chinese chars and lowercasing.
 */
class Bert(
    /**
     * Whether to do the bert basic cleaning:
     * 1. Remove any control
     * 2. Replace all sorts of whitespace by the classic one
     */
    val cleanText: Boolean = true,
    /** Whether to put spaces around chinese characters so they get split */
    val handleChineseChars: Boolean = true,
    /** Whether to strip accents */
    val stripAccents: Boolean = true,
    /** Whether to lowercase the input */
    val lowercase: Boolean = true
) : Normalizer(NormalizerWrapper(bert_normalizer = BertNormalizer(
    cleanText,
    handleChineseChars,
    stripAccents,
    lowercase
)))
/** NFD Unicode normalizer */
class Nfd: Normalizer(NormalizerWrapper(nfd = NNfd()))
/** NFKD Unicode normalizer */
class Nfkd: Normalizer(NormalizerWrapper(nfkd = NNfkd()))
/** NFC Unicode normalizer */
class Nfc: Normalizer(NormalizerWrapper(nfc = NNfc()))
/** NFKC Unicode normalizer */
class Nfkc: Normalizer(NormalizerWrapper(nfkc = NNfkc()))
/** NMT Unicode normalizer */
class Nmt: Normalizer(NormalizerWrapper(nmt = NNmt()))
/**
 * Strip whitespaces from the left and/or right of the string.
 * whitespaces defined by https://www.unicode.org/reports/tr44/ (Unicode Character Database)
 * https://www.unicode.org/Public/UCD/latest/ucd/PropList.txt
 */
class StripNormalizer(
    /** Whether to strip whitespaces from the left */
    val stripLeft: Boolean,
    /** Whether to strip whitespaces from the right */
    val stripRight: Boolean
): Normalizer(NormalizerWrapper(strip_normalizer = SN(stripLeft, stripRight)
))
/**
 * This normalizer removes combining marks from a normalized string.
 * Different from unicode as it does not attempt to modify non ascii languages
 */
class StripAccents(): Normalizer(NormalizerWrapper(strip_accents = SA()))
/**
 * Allows concatenating multiple other [Normalizer] as a sequence.
 * All the normalizers are run in sequence in the given order.
 */
class Sequence(
    /** The normalizers that will be run in sequence */
    val normalizers: List<Normalizer>
) : Normalizer(NormalizerWrapper(sequence = SQ(
    normalizers.map { getAddress(it.instancePtr) }
)))
/** Lowercases the input string */
class Lowercase: Normalizer(NormalizerWrapper(lowercase = LC()))
/** Prepends a string */
class Prepend(
    /** The string we want to prepend */
    val prepended: String
): Normalizer(NormalizerWrapper(prepend = P(prepended)))
/** Takes every occurrence of a regex pattern and replaces it by the given content */
class Replace: Normalizer {
    /** Pattern to look for, can be a string or a regex */
    val pattern: String
    /** Content to replace the parts that match the "Pattern" with */
    val content: String
    /** Use this constructor to replace exact string matches. The string will be escaped */
    constructor(pattern: String, content: String): super(NormalizerWrapper(replace = R(
        string_replacement = pattern,
        content = content
    )))
    {
        this.pattern = pattern
        this.content = content
    }
    /** Use this constructor to replace using a regex pattern for matches */
    constructor(pattern: Regex, content: String): super(NormalizerWrapper(replace = R(
        regex_replacement = pattern.pattern,
        content = content
    )))
    {
        this.pattern = pattern.pattern
        this.content = content
    }
}
/** Aimed to emulate https://github.com/google/sentencepiece
 * You probably shouldn't use this
 */
class Precompiled(val precopiledCharsMap: ByteString): Normalizer(NormalizerWrapper(precompiled = PC(
    precopiledCharsMap
)))

class ByteLevel(): Normalizer(NormalizerWrapper(byte_level = BL()))