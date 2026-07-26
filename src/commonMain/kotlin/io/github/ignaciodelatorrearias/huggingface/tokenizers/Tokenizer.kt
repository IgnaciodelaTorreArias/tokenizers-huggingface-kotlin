package io.github.ignaciodelatorrearias.huggingface.tokenizers

import io.github.ignaciodelatorrearias.ferrusnexus.ForeignInstance
import io.github.ignaciodelatorrearias.ferrusnexus.NativePointer
import io.github.ignaciodelatorrearias.ferrusnexus.getAddress
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.DecoderWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.errors.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.decoders.DecoderWrapperParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.processors.ProcessorWrapperParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.models.ModelWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers.Normalizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pretokenizers.PreTokenizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.processors.PostProcessorWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.Encoding
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.padding.PaddingParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.truncation.TruncationParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.trainers.AddedToken
import io.github.ignaciodelatorrearias.huggingface.tokenizers.trainers.TrainerWrapper
import kotlin.jvm.JvmOverloads

class Tokenizer : ForeignInstance {
    internal constructor(ptr: NativePointer) : super() {
        instancePtr = ptr
    }

    /**
     * Loads a tokenizer from a JSON file
     * @param path A path to a local JSON file representing a previously serialized Tokenizer
     * @throws [TokenizerLoadFileException]
     *
     * It's possible for this method to throw other types of exceptions like ([NullPointerException], [IllegalStateException], etc.).
     *
     * This indicates an issue with the library, please open an issue at https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin
     */
    @Throws(TokenizerLoadFileException::class)
    constructor(path: String) {
        instancePtr = tokenizerFromFile(TokenizerFromFile(file_ = path))
    }

    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freeTokenizer
    }

    /**
     * Trains a Tokenizer and saves it as a JSON file.
     *
     * @param files A collection of paths to local files to use as training data
     * @param savePath The path in which the JSON file should be saved
     * @param model Trained algorithm that defines how text is split into tokens
     * @param trainer A trainer has the responsibility to train a model. We feed it with lines/sentences, and then it can train the given Model
     */
    class Builder(
        private val files: List<String>,
        private val savePath: String,
        private val model: ModelWrapper,
        private val trainer: TrainerWrapper
    ) {
        private var pretty: Boolean = false
        private var normalizer: Normalizer? = null
        private var preTokenizer: PreTokenizer? = null
        private var processors: List<PostProcessorWrapper>? = null
        private var decoders: List<DecoderWrapper>? = null
        private var truncation: TruncationParams? = null
        private var padding: PaddingParams? = null

        /** Whether the JSON file should be saved with a pretty more human-readable format */
        fun pretty(value: Boolean) = apply { pretty = value }

        /** Takes care of pre-processing strings */
        fun normalizer(value: Normalizer) = apply { normalizer = value }

        /** The pre tokenizer is in charge of doing the pre-segmentation step. It splits the given string in multiple substrings, keeping track of the offsets of said substrings */
        fun preTokenizer(value: PreTokenizer) = apply { preTokenizer = value }

        /** A post processor has the responsibility to post process an encoded output of the Tokenizer. It adds any special tokens that a language model would require */
        fun processors(value: List<PostProcessorWrapper>) = apply { processors = value }

        /** A decoder changes the raw tokens into its more readable form */
        fun decoders(value: List<DecoderWrapper>) = apply { decoders = value }

        /** Truncation shortens input sequences that exceed a specified max length. This is crucial because most models have a fixed maximum input size */
        fun truncation(value: TruncationParams) = apply { truncation = value }

        /** If [truncation] takes care of cases when an input sequence exceeds a max length, padding takes care when the input sequence is shorter */
        fun padding(value: PaddingParams) = apply { padding = value }

        /**
         * Builds the final tokenizer
         * @throws [IllegalArgumentException]
         * @throws [TokenizerBuildException]
         * @throws [TokenizerTrainingException]
         * @throws [TokenizerSaveException]
         *
         * It's possible for this method to throw other types of exceptions like ([NullPointerException], [IllegalStateException], etc.).
         *
         * This indicates an issue with the library, please open an issue at https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin
         */
        @Throws(
            IllegalArgumentException::class,
            TokenizerBuildException::class,
            TokenizerTrainingException::class,
            TokenizerSaveException::class
        )
        fun build(): Tokenizer {
            val trainingParams = TokenizerFromTrain(
                files = files,
                save_path = savePath,
                model = model,
                trainer = trainer,
                pretty = pretty,
                normalizer = normalizer?.let { getAddress(getInstancePtr(it)) },
                pre_tokenizer = preTokenizer?.let { getAddress(getInstancePtr(it)) },
                processor = processors?.let { ProcessorWrapperParams(params = it) },
                decoder = decoders?.let { DecoderWrapperParams(params = it) },
                truncation = truncation,
                padding = padding
            )
            return Tokenizer(tokenizerFromTrain(trainingParams))
        }
    }

    /**
     * Decodes a collection of token ids'
     * @param ids The tokens ids'
     * @param skipSpecialTokens
     * @return The string result of the decoding
     * @throws [TokenizerDecodingException]
     *
     * It's possible for this method to throw other types of exceptions like ([NullPointerException], [IllegalStateException], etc.).
     *
     * This indicates an issue with the library, please open an issue at https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin
     */
    @Throws(TokenizerDecodingException::class)
    fun decode(
        ids: List<Int>,
        skipSpecialTokens: Boolean
    ): String {
        return decode(instancePtr, DecodeParams(ids, skipSpecialTokens)).decoded
    }

    /**
     * Encodes a string into the corresponding token ids'
     * @param input The string to encode
     * @param addSpecialTokens Whether to add special tokens
     * @param input2 An optional 2nd input for dual sequences
     * @param includeTypeIds Type of the IDs.
     * @param includeTokens Tokens (string) associated to each ID.
     * @param includeWords Indices of the word associated to each token/ID.
     * @param includeOffsets Offsets of the token/ID. If false this will internally use encode_fast
     * @param includeSpecialTokensMask Mask identifying special tokens.
     * @param includeAttentionMask Mask identifying padding tokens for the attention mechanism.
     * @param includeOverflowing If false the return will only contain 1 [Encoding]
     * @param charOffsets Uses offsets relative to chars instead of bytes
     *
     * The include* arguments help improve performance since unused data is not serialized/deserialized preventing over fetching
     * @return The Encodings with the contents as specified by the parameters
     * @throws [TokenizerEncodingException]
     *
     * It's possible for this method to throw other types of exceptions like ([NullPointerException], [IllegalStateException], etc.).
     *
     * This indicates an issue with the library, please open an issue at https://github.com/IgnaciodelaTorreArias/tokenizers-huggingface-kotlin
     */
    @JvmOverloads
    @Throws(TokenizerEncodingException::class)
    fun encode(
        input: String,
        addSpecialTokens: Boolean,
        input2: String? = null,
        includeTypeIds: Boolean = false,
        includeTokens: Boolean = false,
        includeWords: Boolean = false,
        includeOffsets: Boolean = false,
        includeSpecialTokensMask: Boolean = false,
        includeAttentionMask: Boolean = false,
        includeOverflowing: Boolean = false,
        charOffsets: Boolean = false
    ): List<Encoding> {
        val encodeParams = EncodeParams(
            input,
            input2,
            addSpecialTokens,
            includeTypeIds,
            includeTokens,
            includeWords,
            includeOffsets,
            includeSpecialTokensMask,
            includeAttentionMask,
            includeOverflowing,
            charOffsets
        )
        return encode(instancePtr, encodeParams).encodings
    }

    /** Set the added vocab’s splitting scheme */
    fun setEncodeSpecialTokens(value: Boolean) {
        setEncodeSpecialTokens(instancePtr, SetEncodeSpecialTokensParams(value))
    }

    /**
     * Add the given tokens to the added vocabulary
     * @param tokens Tokens to be added to the vocabulary
     * @param special Whether the tokens should be added as special tokens
     * @throws [TokenizerAddedVocabException]
     */
    @Throws(TokenizerAddedVocabException::class)
    fun addTokens(tokens: List<AddedToken>, special: Boolean) {
        addTokens(instancePtr, AddTokenParams(tokens, special))
    }
}
