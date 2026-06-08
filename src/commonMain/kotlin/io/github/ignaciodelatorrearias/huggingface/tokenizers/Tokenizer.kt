package io.github.ignaciodelatorrearias.huggingface.tokenizers

import io.github.ignaciodelatorrearias.huggingFace.tokenizers.tokenizer.padding.PaddingParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.decoders.DecoderWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.NativePointer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.decoders.DecoderWrapperParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.processors.ProcessorWrapperParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.tokenizer.*
import io.github.ignaciodelatorrearias.huggingface.tokenizers.models.ModelWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.normalizers.Normalizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.pretokenizers.PreTokenizer
import io.github.ignaciodelatorrearias.huggingface.tokenizers.processors.PostProcessorWrapper
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.Encoding
import io.github.ignaciodelatorrearias.huggingface.tokenizers.tokenizer.truncation.TruncationParams
import io.github.ignaciodelatorrearias.huggingface.tokenizers.trainers.AddedToken
import io.github.ignaciodelatorrearias.huggingface.tokenizers.trainers.TrainerWrapper

class Tokenizer: ForeignInstance {
    internal constructor(ptr: NativePointer): super() {
        instancePtr = ptr
    }
    override fun freeFunc(): (NativePointer) -> Unit {
        return ::freeTokenizer
    }
    companion object {
        /** Loads a tokenizer from a JSON file */
        fun fromFile(path: String): Tokenizer {
            return Tokenizer(tokenizerFromFile(TokenizerFromFile(file_ = path)))
        }
        /**
         * Trains a Tokenizer and saves it as a JSON file.
         * Arguments:
         * - files: A collection of paths to local files to use as training data
         * - savePath: The path in which the JSON file should be saved
         * - model: Trained algorithm that defines how text is split into tokens
         * - trainer: A trainer has the responsibility to train a model. We feed it with lines/sentences and then it can train the given Model
         * - pretty: Whether the JSON file should be saved with a pretty more human readable format
         * - normalizer: Takes care of pre-processing strings
         * - preTokenizer: The pre tokenizer is in charge of doing the pre-segmentation step. It splits the given string in multiple substrings, keeping track of the offsets of said substrings
         * - processors: A post processor has the responsibility to post process an encoded output of the Tokenizer. It adds any special tokens that a language model would require
         * - decoders: A decoder changes the raw tokens into its more readable form
         * - truncation: Truncation shortens input sequences that exceed a specified max length. This is crucial because most models have a fixed maximum input size
         * - padding: If [truncation] takes care of cases when an input sequence exceeds a max length, padding takes care when the input sequence is shorter
         */
        fun fromTrain(
            files: List<String>,
            savePath: String,
            model: ModelWrapper,
            trainer: TrainerWrapper,
            pretty: Boolean = false,
            normalizer: Normalizer? = null,
            preTokenizer: PreTokenizer? = null,
            processors: List<PostProcessorWrapper>? = null,
            decoders: List<DecoderWrapper>? = null,
            truncation: TruncationParams? = null,
            padding: PaddingParams? = null
        ): Tokenizer {
            val trainingParams = TokenizerFromTrain(
                files = files,
                save_path = savePath,
                model = model,
                trainer = trainer,
                pretty = pretty,
                normalizer = normalizer?.let { getAddress(it.instancePtr) },
                pre_tokenizer = preTokenizer?.let { getAddress(it.instancePtr) },
                processor = processors?.let { ProcessorWrapperParams(params = it) },
                decoder = decoders?.let { DecoderWrapperParams(params = it) },
                truncation = truncation?.let { it },
                padding = padding?.let { it }
            )
            return Tokenizer(tokenizerFromTrain(trainingParams))
        }
    }
    /** Decodes a collection of token ids' */
    fun decode(
        ids: List<Int>,
        skipSpecialTokens: Boolean
    ): String {
        return decode(instancePtr, DecodeParams(ids, skipSpecialTokens)).decoded
    }
    /**
     * Encodes a string into the corresponding token ids'
     * Arguments:
     * - input: The string to encode
     * - addSpecialTokens: Whether to add special tokens
     * - input2: An optional 2nd input for dual sequences
     * - includeTypeIds: Type of the IDs.
     * - includeTokens: Tokens (string) associated to each ID.
     * - includeWords: Indices of the word associated to each token/ID.
     * - includeOffsets: Offsets of the token/ID. If false this will internally use encode_fast
     * - includeSpecialTokensMask: Mask identifying special tokens.
     * - includeAttentionMask: Mask identifying padding tokens for the attention mechanism.
     * - includeOverflowing: If false the return will only contain 1 [Encoding]
     * - charOffsets: Uses offsets relative to chars instead of bytes
     * The include* arguments help improve performance since unused data is not serialized/deserialized preventing over fetching
     */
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
    /** Add the given tokens to the added vocabulary */
    fun addTokens(tokens: List<AddedToken>, special: Boolean) {
        addTokens(instancePtr, AddTokenParams(tokens, special))
    }
}

