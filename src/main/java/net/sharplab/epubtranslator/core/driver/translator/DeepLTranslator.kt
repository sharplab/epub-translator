package net.sharplab.epubtranslator.core.driver.translator

import com.deepl.api.DeepLClient
import com.deepl.api.DeepLClientOptions
import com.deepl.api.DeepLException
import com.deepl.api.TagHandlingMode
import com.deepl.api.TextResult
import com.deepl.api.TextTranslationOptions
import net.sharplab.epubtranslator.core.service.EPubTranslatorServiceImpl

class DeepLTranslator(apiEndpoint: String, apiKey: String) : Translator {

    private val deepLApi : DeepLClient;

    init {
        val clientOptions = DeepLClientOptions().setServerUrl(apiEndpoint)
        deepLApi = DeepLClient(apiKey, clientOptions)
    }

    override fun translate(texts: List<String>, srcLang: String, dstLang: String): List<String> {
        if (texts.isEmpty()) {
            return emptyList()
        }
        val translations: List<TextResult>
        try {
            val textTranslatorOptions = TextTranslationOptions()
                .setNonSplittingTags(EPubTranslatorServiceImpl.INLINE_ELEMENT_NAMES)
                .setIgnoreTags(IGNORE_ELEMENT_NAMES)
                .setTagHandling(TagHandlingMode.Xml)
            translations = deepLApi.translateText(texts, srcLang, dstLang, textTranslatorOptions)
        } catch (e: DeepLException) {
            throw DeepLTranslatorException("DeepL error is thrown", e)
        }
        return translations.map{ it.text }
    }

    companion object {
        private val IGNORE_ELEMENT_NAMES = listOf("abbr", "b", "cite", "code", "data", "dfn", "kbd", "rp", "rt", "rtc", "ruby", "samp", "time", "var")
    }

}