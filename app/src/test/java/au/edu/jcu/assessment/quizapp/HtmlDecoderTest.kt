package au.edu.jcu.assessment.quizapp

import au.edu.jcu.assessment.quizapp.domain.logic.HtmlDecoder
import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlDecoderTest {

    @Test
    fun decodesNamedEntities() {
        val input = "It&#039;s a &quot;quote&quot; &amp; more"
        assertEquals("It's a \"quote\" & more", HtmlDecoder.decode(input))
    }

    @Test
    fun decodesNumericEntity() {
        assertEquals("Café", HtmlDecoder.decode("Caf&#233;"))
    }

    @Test
    fun plainText_isUnchanged() {
        assertEquals("Hexadecimal", HtmlDecoder.decode("Hexadecimal"))
    }
}
