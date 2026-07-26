package io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers

import io.github.ignaciodelatorrearias.ferrusnexus.ForeignInstance
import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.ferrusnexus.getAddress
import io.github.ignaciodelatorrearias.huggingface.tokenizers.PipelineString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.errors.NormalizationException
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.freeNormalizerWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.newNormalizerWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalize
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.BertNormalizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizeParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.NormalizerWrapper
import okio.ByteString
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.Replace as R
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.Sequence as SQ
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.ByteLevel as BL
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Lowercase as LC
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfc as NNfc
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfd as NNfd
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfkc as NNfkc
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nfkd as NNfkd
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Nmt as NNmt
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Precompiled as PC
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.Prepend as P
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.StripAccents as SA
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.normalizers.StripNormalizer as SN

/**
 * Represents a normalizer, this is the base class for all normalizers
 *
 * A Normalizer standardizes an input string before it is tokenized
 */
abstract class Normalizer : ForeignInstance {
    constructor(normalizerWrapper: NormalizerWrapper) : super() {
        instancePtr = newNormalizerWrapper(normalizerWrapper)
    }

    /**
     * Affects a [PipelineString] by applying the normalization
     * @param pipelineString The [PipelineString] to normalize
     * @throws [NormalizationException]
     *
     * It's possible for this method to throw other types of exceptions like ([NullPointerException], [IllegalStateException], etc.).
     *
     * This indicates an issue with the library, please open an issue at https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin
     */
    @Throws(NormalizationException::class)
    fun normalize(pipelineString: PipelineString) {
        normalize(instancePtr, NormalizeParams(getAddress(getInstancePtr(pipelineString))))
    }

    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freeNormalizerWrapper
    }
}

/**
 * Takes care of normalizing raw text before giving it to a Bert model.
 *
 * This includes cleaning the text, handling accents, Chinese chars and lowercasing.
 * @param cleanText Whether to do the bert basic cleaning
 * 1. Remove any control
 * 2. Replace all sorts of whitespace by the classic one
 * @param handleChineseChars Whether to put spaces around Chinese characters so they get split
 * @param stripAccents Whether to strip accents
 * @param lowercase Whether to lowercase the input
 */
class Bert(
    val cleanText: Boolean = true,
    val handleChineseChars: Boolean = true,
    val stripAccents: Boolean = true,
    val lowercase: Boolean = true
) : Normalizer(
    NormalizerWrapper(
        bert_normalizer = BertNormalizer(
            cleanText,
            handleChineseChars,
            stripAccents,
            lowercase
        )
    )
)

/** NFD Unicode normalizer */
class Nfd : Normalizer(NormalizerWrapper(nfd = NNfd()))

/** NFKD Unicode normalizer */
class Nfkd : Normalizer(NormalizerWrapper(nfkd = NNfkd()))

/** NFC Unicode normalizer */
class Nfc : Normalizer(NormalizerWrapper(nfc = NNfc()))

/** NFKC Unicode normalizer */
class Nfkc : Normalizer(NormalizerWrapper(nfkc = NNfkc()))

/** NMT Unicode normalizer */
class Nmt : Normalizer(NormalizerWrapper(nmt = NNmt()))

/**
 * Strip whitespaces from the left and/or right of the string.
 *
 * whitespaces defined by https://www.unicode.org/reports/tr44 (Unicode Character Database)
 *
 * https://www.unicode.org/Public/UCD/latest/ucd/PropList.txt
 *
 * @param stripLeft Whether to strip whitespaces from the left
 * @param stripRight Whether to strip whitespaces from the right
 */
class StripNormalizer(
    val stripLeft: Boolean,
    val stripRight: Boolean
) : Normalizer(
    NormalizerWrapper(
        strip_normalizer = SN(stripLeft, stripRight)
    )
)

/**
 * This normalizer removes combining marks from a normalized string.
 * Different from Unicode as it does not attempt to modify non ascii languages
 */
class StripAccents : Normalizer(NormalizerWrapper(strip_accents = SA()))

/**
 * Allows concatenating multiple other [Normalizer] as a sequence.
 * All the normalizers are run in sequence in the given order.
 * @param normalizers The normalizers that will be run in sequence
 */
class Sequence(
    val normalizers: List<Normalizer>
) : Normalizer(
    NormalizerWrapper(
        sequence = SQ(
            normalizers.map { getAddress(getInstancePtr(it)) }
        )))

/** Lowercases the input string */
class Lowercase : Normalizer(NormalizerWrapper(lowercase = LC()))

/**
 * Prepends a string
 * @param prepended The string we want to prepend
 */
class Prepend(
    val prepended: String
) : Normalizer(NormalizerWrapper(prepend = P(prepended)))

/** Takes every occurrence of a regex pattern and replaces it by the given content */
class Replace : Normalizer {
    /** Pattern to look for, can be a string or a regex */
    val pattern: String

    /** Content to replace the parts that match the [pattern] with */
    val content: String

    /**
     * Use this constructor to replace exact string matches. The string will be escaped
     * @param pattern Initializer for [Replace.pattern]
     * @param content Content to replace the parts that match the [pattern]
     */
    constructor(pattern: String, content: String) : super(
        NormalizerWrapper(
            replace = R(
                string_replacement = pattern,
                content = content
            )
        )
    ) {
        this.pattern = pattern
        this.content = content
    }

    /**
     * Use this constructor to replace exact string matches. The string will be escaped
     * @param pattern Initializer for [Replace.pattern]
     * @param content Content to replace the parts that match the [pattern]
     */
    constructor(pattern: Regex, content: String) : super(
        NormalizerWrapper(
            replace = R(
                regex_replacement = pattern.pattern,
                content = content
            )
        )
    ) {
        this.pattern = pattern.pattern
        this.content = content
    }
}

/**
 * Aimed to emulate https://github.com/google/sentencepiece
 *
 * You probably shouldn't use this
 */
class Precompiled(val precopiledCharsMap: ByteString) : Normalizer(
    NormalizerWrapper(
        precompiled = PC(
            precopiledCharsMap
        )
    )
)

class ByteLevel : Normalizer(NormalizerWrapper(byte_level = BL()))