package app.wakil.agent.data.integrations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JobRadarContractTest {
    @Test
    fun parsesOnlyValidPublicOffers() {
        val json = """
            [
              {
                "uid": "a",
                "text": "Responsable événementiel à Alger",
                "source": "Emploitic",
                "url": "https://emploitic.com/offres/test",
                "score": 8,
                "found_at": "2026-12-01T08:00",
                "event": true
              },
              {
                "uid": "b",
                "text": "too short",
                "url": "javascript:alert(1)",
                "score": 10
              },
              {
                "uid": "c",
                "text": "Une offre sans lien valable",
                "url": "",
                "score": 7
              }
            ]
        """.trimIndent()

        val offers = JobRadarContract.parse(json)

        assertEquals(1, offers.size)
        assertEquals("a", offers.single().uid)
        assertEquals("Emploitic", offers.single().source)
        assertTrue(offers.single().event)
        assertEquals(8, offers.single().score)
    }

    @Test
    fun rejectsDuplicateUrlsAndInvalidJson() {
        val json = """
            [
              {"uid":"one","text":"Première offre valide pour Alger","url":"https://example.dz/a","score":5},
              {"uid":"two","text":"Deuxième offre valide pour Alger","url":"https://example.dz/a","score":6},
              {"uid":"three","text":"Offre dangereuse avec un protocole interdit","url":"javascript:alert(1)","score":9}
            ]
        """.trimIndent()

        assertEquals(1, JobRadarContract.parse(json).size)
        assertTrue(JobRadarContract.parse("{bad json").isEmpty())
    }
}
