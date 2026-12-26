package app.orbis

import app.orbis.domain.classifier.ModelClassifier
import app.orbis.domain.model.ModelGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelClassifierTest {
    @Test
    fun manualOverrideWins() {
        assertEquals(ModelGroup.IMAGE, ModelClassifier.classify("gpt-5", manualOverride = ModelGroup.IMAGE))
    }

    @Test
    fun classifiesByNameRules() {
        assertEquals(ModelGroup.TEXT, ModelClassifier.classify("claude-sonnet-5"))
        assertEquals(ModelGroup.TEXT, ModelClassifier.classify("gemini-4-carbon"))
        assertEquals(ModelGroup.IMAGE, ModelClassifier.classify("flux-pro-1"))
        assertEquals(ModelGroup.SPEECH, ModelClassifier.classify("gemini-3.8-flash-tts"))
        assertEquals(ModelGroup.TRANSCRIPTION, ModelClassifier.classify("whisper-1"))
        assertEquals(ModelGroup.VIDEO, ModelClassifier.classify("veo-3"))
        assertEquals(ModelGroup.OTHER, ModelClassifier.classify("text-embedding-3-large"))
    }
}
