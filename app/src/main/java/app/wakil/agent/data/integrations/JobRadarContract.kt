package app.wakil.agent.data.integrations

import org.json.JSONArray

data class JobRadarOffer(
    val uid: String,
    val title: String,
    val text: String,
    val source: String,
    val url: String,
    val score: Int,
    val foundAt: String,
    val event: Boolean,
)

object JobRadarContract {
    const val OFFERS_URL =
        "https://mirouamar97.github.io/jobradar-online/data/offers.json"

    fun parse(json: String): List<JobRadarOffer> {
        val root = runCatching { JSONArray(json) }.getOrElse { return emptyList() }
        val seen = HashSet<String>()
        val result = mutableListOf<JobRadarOffer>()

        for (i in 0 until root.length()) {
            val item = runCatching { root.getJSONObject(i) }.getOrNull() ?: continue
            val uid = item.optString("uid").trim()
            val text = item.optString("text").trim()
            val url = item.optString("url").trim()
            val score = item.optInt("score").coerceIn(0, 10)
            if (text.length < 20) continue
            if (!url.startsWith("https://") && !url.startsWith("http://")) continue
            if (!seen.add(url)) continue

            val title = text.lineSequence().firstOrNull()?.take(120).orEmpty()
            result += JobRadarOffer(
                uid = uid,
                title = title,
                text = text,
                source = item.optString("source").trim().ifBlank { "JobRadar Online" },
                url = url,
                score = score,
                foundAt = item.optString("found_at").trim(),
                event = item.optBoolean("event", false),
            )
            if (result.size == 300) break
        }
        return result
    }
}
