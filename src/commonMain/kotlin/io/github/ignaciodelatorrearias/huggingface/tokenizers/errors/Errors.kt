package io.github.ignaciodelatorrearias.huggingface.tokenizers.errors

import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.CallStatus
import io.github.ignaciodelatorrearias.huggingface.tokenizers.internal.errors.Error as LibError

class NormalizationException(details: String) : Error(details)
class PreTokenizationException(details: String) : Error(details)
class TokenizerBuildException(details: String) : Error(details)
class TokenizerTrainingException(details: String) : Error(details)
class TokenizerSaveException(details: String) : Error(details)
class TokenizerLoadFileException(details: String) : Error(details)
class TokenizerEncodingException(details: String) : Error(details)
class TokenizerDecodingException(details: String) : Error(details)
class TokenizerAddedVocabException(details: String) : Error(details)

internal fun throwErrors(status: Int, libError: LibError?) {
    val details = libError?.details ?: ""
    val callStatus = CallStatus.fromValue(status)
    when (callStatus) {
        CallStatus.OK -> return
        CallStatus.DECODE_ERROR -> throw IllegalStateException("Decode error")
        CallStatus.INVALID_ARGUMENTS_DETAILS,
        CallStatus.INVALID_ARGUMENTS -> throw IllegalArgumentException(details)

        CallStatus.UNKNOWN_ENUM_VALUE -> throw IndexOutOfBoundsException()
        CallStatus.EMPTY_PARAMS -> throw IllegalArgumentException("A required field is not present")
        CallStatus.INVALID_POINTER_DETAILS -> throw NullPointerException(details)

        CallStatus.NORMALIZATION_ERROR_DETAILS -> throw NormalizationException(details)
        CallStatus.PRE_TOKENIZATION_ERROR_DETAILS -> throw PreTokenizationException(details)
        CallStatus.TOKENIZER_BUILD_ERROR_DETAILS -> throw TokenizerBuildException(details)
        CallStatus.TOKENIZER_TRAINING_ERROR_DETAILS -> throw TokenizerTrainingException(details)
        CallStatus.TOKENIZER_SAVE_ERROR_DETAILS -> throw TokenizerSaveException(details)
        CallStatus.TOKENIZER_LOAD_FILE_ERROR_DETAILS -> throw TokenizerLoadFileException(details)
        CallStatus.TOKENIZER_ENCODING_ERROR_DETAILS -> throw TokenizerEncodingException(details)
        CallStatus.TOKENIZER_DECODING_ERROR_DETAILS -> throw TokenizerDecodingException(details)
        CallStatus.TOKENIZER_ADDED_VOCAB_ERROR_DETAILS -> throw TokenizerAddedVocabException(details)
        else -> {
            if (status > 0)
                throw Error("Unknown error occurred, code: $status, details: $details")
            else
                throw Error("Unknown error occurred, code: $status")
        }
    }
}