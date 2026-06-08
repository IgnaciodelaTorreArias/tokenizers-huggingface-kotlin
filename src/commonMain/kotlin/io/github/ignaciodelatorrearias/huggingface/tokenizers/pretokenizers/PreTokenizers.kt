package io.github.ignaciodelatorrearias.huggingface.tokenizers.pretokenizers

import io.github.ignaciodelatorrearias.huggingface.tokenizers.ForeignInstance
import io.github.ignaciodelatorrearias.huggingface.tokenizers.PipelineString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.PreTokenizerWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.PreTokenizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.BertPreTokenizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.commons.ByteLevel as BL
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.PrependScheme
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.Metaspace as M
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.Whitespace as WS
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.WhitespaceSplit as WSS
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.Delimiter as D
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.Sequence as SQ
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.Split as S
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.Punctuation as P
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.Digits as Dig
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.UnicodeScripts as US
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.pretokenizers.FixedLength as FL

/**
 * Represents a pre-tokenizer, which is used to split text into smaller pieces.
 * For example the most common pre-tokenizer is the Whitespace, which splits text on 'whitespace characters' like spaces.
 */
abstract class PreTokenizer: ForeignInstance {
    constructor(preTokenizerWrapper: PreTokenizerWrapper): super() {
        instancePtr = newPreTokenizerWrapper(preTokenizerWrapper)
    }
    /** Splits the given string in multiple substrings, keeping track of the offsets of said substrings */
    fun preTokenize(pipelineString: PipelineString) {
        preTokenize(instancePtr, PreTokenizeParams(getAddress(pipelineString.instancePtr)))
    }
    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freePreTokenizerWrapper
    }
}
/** Splits on whitespaces and punctuation */
class Bert: PreTokenizer(PreTokenizerWrapper(bert_pre_tokenizer = BertPreTokenizer()))
/**
 * Provides all the necessary steps to handle the BPE tokenization at the byte-level.
 * Takes care of all the required processing steps to transform a UTF-8 string as needed before and after the BPE model does its job
 */
class ByteLevel(
    /** Whether to add a leading space to the first word. This allows to treat the leading word just as any other word */
    val addPrefixSpace: Boolean = true,
    /** Whether the post processing step should trim offsets to avoid including whitespaces */
    val trimOffsets: Boolean = true,
    /** Whether to use the standard GPT2 regex for whitespace splitting Set it to False if you want to use your own splitting */
    val useRegex: Boolean = true
): PreTokenizer(PreTokenizerWrapper(byte_level = BL(addPrefixSpace, trimOffsets)))
/** Replaces all the spaces with the provided meta character and then splits on this character */
class Metaspace(
    /** The Meta character */
    val replacementChar: Char,
    /**
     * Enum representing options for the metaspace prepending scheme.
     * FIRST -> Specifies that the scheme should be prepended only once, on the first split
     * NEVER -> Specifies that the space should not be prepended
     * ALWAYS -> Specifies that the scheme should always be prepended.
     */
    val prependScheme: PrependScheme,
    /** Whether splitting at the end of the replacement */
    val split: Boolean
): PreTokenizer(PreTokenizerWrapper(metaspace = M(
    replacementChar.toString(),
    prependScheme,
    split
)))
/** Uses the inverted regex expression: "\w+|[^\w\s]+" for distinguishing whitespaces */
class Whitespace: PreTokenizer(PreTokenizerWrapper(whitespace = WS()))
///** Whitespaces defined by https://www.unicode.org/reports/tr44/ Unicode Character Database https://www.unicode.org/Public/UCD/latest/ucd/PropList.txt */
class WhitespaceSplit: PreTokenizer(PreTokenizerWrapper(whitespace_split = WSS()))
/** Splits on the [Delimiter.delimiterChar] */
class Delimiter(
    /** The char to use as delimiter */
    val delimiterChar: Char
): PreTokenizer(PreTokenizerWrapper(delimiter = D(delimiterChar.toString())))
/**
 * Allows concatenating multiple other [PreTokenizer] as a sequence.
 * All the pre-tokenizers are run in sequence in the given order.
 */
class Sequence(
    /** The pre-tokenizers that will be run in sequence */
    val preTokenizers: List<PreTokenizer>
) : PreTokenizer(PreTokenizerWrapper(sequence = SQ(
        preTokenizers.map { getAddress(it.instancePtr) }
)))
/** Gives control on splitting behavior by using regex to determine the splitting points */
class Split: PreTokenizer {
    /**
     * The pattern used to find splitting points.
     * Even though here is a string, internally is managed as regex pattern
     */
    val pattern: String
    /**
     * Defines the expected behavior for the delimiter of a Split Pattern
     * When splitting on `'-'` for example, with input `the-final--countdown`:
     *  - Removed => `\[ "the", "final", "countdown" \]`
     *  - Isolated => `\[ "the", "-", "final", "-", "-", "countdown" \]`
     *  - MergedWithPrevious => `\[ "the-", "final-", "-", "countdown" \]`
     *  - MergedWithNext => `\[ "the", "-final", "-", "-countdown" \]`
     *  - Contiguous => `\[ "the", "-", "final", "--", "countdown" \]`
     */
    val behavior: SplitDelimiterBehavior
    /** Whether to invert the [Split.pattern].
     * Useful whe you use <see cref="Split.Split(Regex, SplitDelimiterBehavior, bool)"/>
     */
    val invert: Boolean
    /** Scapes the [Split.pattern] and uses regex to the splitting */
    constructor(pattern: String, behavior: SplitDelimiterBehavior, invert: Boolean): super(PreTokenizerWrapper(split = S(
        string_split = pattern,
        behavior = behavior,
        invert = invert
    )))
    {
        this.pattern = pattern
        this.behavior = behavior
        this.invert = invert
    }
    /** Uses the regex as you specify it */
    constructor(pattern: Regex, behavior: SplitDelimiterBehavior, invert: Boolean): super(PreTokenizerWrapper(split = S(
        string_split = pattern.toString(),
        behavior = behavior,
        invert = invert
    )))
    {
        this.pattern = pattern.toString()
        this.behavior = behavior
        this.invert = invert
    }
}
/** Splits on ASCII punctuation characters and (Pc, Pd, Pe, Pf, Pi, Po, or Ps) Unicode categories */
class Punctuation(
    /**
     * Defines the expected behavior for the delimiter of a Split Pattern
     * When splitting on `'-'` for example, with input `the-final--countdown`:
     *  - Removed => `\[ "the", "final", "countdown" \]`
     *  - Isolated => `\[ "the", "-", "final", "-", "-", "countdown" \]`
     *  - MergedWithPrevious => `\[ "the-", "final-", "-", "countdown" \]`
     *  - MergedWithNext => `\[ "the", "-final", "-", "-countdown" \]`
     *  - Contiguous => `\[ "the", "-", "final", "--", "countdown" \]`
     */
    val behavior: SplitDelimiterBehavior
): PreTokenizer(PreTokenizerWrapper(punctuation = P(behavior)))
/** Pre tokenizes the numbers into single tokens */
class Digits(
    /** If set to true all digits are splitted into individual tokens */
    val individualDigits: Boolean
): PreTokenizer(PreTokenizerWrapper(digits = Dig(individualDigits)))

/**
 * This pre-tokenizer splits on characters that belong to different language family.
 * It roughly follows https://github.com/google/sentencepiece/blob/master/data/Scripts.txt
 * Actually Hiragana and Katakana are fused with Han, and 0x30FC is Han too. This mimics SentencePiece Unigram implementation.
 */
class UnicodeScripts: PreTokenizer(PreTokenizerWrapper(unicode_scripts = US()))
/** Creates fixed length splits */
class FixedLength(
    /** The length of the splits */
    val length: Long
): PreTokenizer(PreTokenizerWrapper(fixed_length = FL(length)))