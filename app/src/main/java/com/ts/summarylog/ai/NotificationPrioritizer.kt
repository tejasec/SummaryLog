package com.ts.summarylog.ai

import com.ts.summarylog.NotificationItem

object NotificationPrioritizer {

    private val STOP_WORDS = setOf(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are",
        "aren't", "as", "at", "be", "because", "been", "before", "being", "below", "between",
        "both", "but", "by", "can't", "cannot", "could", "couldn't", "did", "didn't", "do", "does",
        "doesn't", "doing", "don't", "down", "during", "each", "few", "for", "from", "further",
        "had", "hadn't", "has", "hasn't", "have", "haven't", "having", "he", "he'd", "he'll",
        "he's", "her", "here", "here's", "hers", "herself", "him", "himself", "his", "how",
        "how's", "i", "i'd", "i'll", "i'm", "i've", "if", "in", "into", "is", "isn't", "it",
        "it's", "its", "itself", "let's", "me", "more", "most", "mustn't", "my", "myself",
        "no", "nor", "not", "of", "off", "on", "once", "only", "or", "other", "ought", "our",
        "ours", "ourselves", "out", "over", "own", "same", "shan't", "she", "she'd", "she'll",
        "she's", "should", "shouldn't", "so", "some", "such", "than", "that", "that's", "the",
        "their", "theirs", "them", "themselves", "then", "there", "there's", "these", "they",
        "they'd", "they'll", "they're", "they've", "this", "those", "through", "to", "too",
        "under", "until", "up", "very", "was", "wasn't", "we", "we'd", "we'll", "we're",
        "we've", "were", "weren't", "what", "what's", "when", "when's", "where", "where's",
        "which", "while", "who", "who's", "whom", "why", "why's", "with", "won't", "would",
        "wouldn't", "you", "you'd", "you'll", "you're", "you've", "your", "yours", "yourself",
        "yourselves", "summarize", "summary", "give", "tell", "show", "list", "check", "please"
    )

    private val OTP_REGEX = Regex("\\b\\d{4,8}\\b")

    /**
     * Prioritizes notifications matching query keywords and fills the remainder with recent items.
     *
     * @param query The user's query or prompt.
     * @param notifications The available pool of notifications (typically ordered newest first).
     * @param limit Maximum number of notifications to include in the context.
     * @return Deduplicated list of up to [limit] notifications with relevant items prioritized.
     */
    fun prioritize(
        query: String,
        notifications: List<NotificationItem>,
        limit: Int
    ): List<NotificationItem> {
        if (notifications.isEmpty()) return emptyList()
        val safeLimit = limit.coerceAtLeast(1)

        val terms = query.lowercase()
            .split(Regex("[^a-zA-Z0-9]+"))
            .filter { it.length >= 2 && !STOP_WORDS.contains(it) }

        if (terms.isEmpty()) {
            return notifications.take(safeLimit)
        }

        val isCodeQuery = query.contains("otp", ignoreCase = true) || query.contains("code", ignoreCase = true)

        val scored = notifications.map { item ->
            var score = 0
            val appLower = item.appName.lowercase()
            val titleLower = item.title.lowercase()
            val textLower = item.text.lowercase()

            for (term in terms) {
                if (appLower.contains(term)) score += 5
                if (titleLower.contains(term)) score += 4
                if (textLower.contains(term)) score += 2
            }

            if (isCodeQuery && (OTP_REGEX.containsMatchIn(textLower) || textLower.contains("code") || textLower.contains("otp"))) {
                score += 10
            }

            item to score
        }

        val matching = scored.filter { it.second > 0 }
            .sortedWith(
                compareByDescending<Pair<NotificationItem, Int>> { it.second }
                    .thenByDescending { it.first.timestamp }
            )
            .map { it.first }

        val matchedIds = matching.map { it.id }.toSet()
        val remaining = notifications.filter { it.id !in matchedIds }

        return (matching + remaining).take(safeLimit)
    }
}
