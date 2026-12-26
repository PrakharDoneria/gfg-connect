package com.example.util

import com.example.data.model.CommunityPost

object PostQualityFilter {

    private val JUNK_EXACT = setOf(
        "hi", "hii", "hiii", "hiiii", "hy", "hlo", "helo", "hello", "helloo", "hellooo",
        "hey", "heyy", "heyyy", "hola", "namaste", "yo", "sup", "wassup", "whatsup",
        "gm", "gn", "good morning", "good evening", "good afternoon", "good night",
        "test", "testing", "test post", "testing post", "just testing", "sample",
        "demo", "check", "checking", "trial", "dummy", "temp", "tmp",
        "asdf", "asdfg", "qwerty", "abc", "abcd", "xyz", "123", "1234", "12345",
        "first post", "my first post", "new post", "hello world", "hi everyone",
        "hello everyone", "hey everyone", "hi all", "hello all", "hey all",
        "hi friends", "hello friends", "hi guys", "hello guys", "hey guys",
        "anyone here", "how are you", "ok", "okay", "nothing", "none", "na", "n/a",
        "ignore", "please ignore", "plz ignore", "delete", "pls delete",
        "nice", "good", "great", "awesome", "cool", "thanks", "thank you", "thx",
        "follow me", "like", "sub", "subscribe", "haha", "hahaha", "lol", "bro", "hi bro", "hello bro",
    )

    private val JUNK_PREFIX_REGEX = Regex(
        """^(hi+|he+y+|he+llo+|test(ing)?|check(ing)?|demo|sample|asdf+|qwert+y+|ok(ay)?|good\s+(morning|night|evening|afternoon)|namaste|gm|gn)[\s!.,?~]*$""",
        RegexOption.IGNORE_CASE,
    )

    private val NOISE_WORD_REGEX = Regex(
        """^(hi+|he+y+|he+llo+|test(ing)?|bro|all|everyone|guys|friends|sir|mam|there|world|post|just|for|a|is|this|my|first|new|again|here|now|ok|gm|gn|please|plz|ignore|check|sample|demo|123+|abc+|xyz+)$""",
        RegexOption.IGNORE_CASE,
    )

    private val HASHTAG_TOKEN_REGEX = Regex("""#[A-Za-z0-9_]+""")
    private val PUNCT_REGEX = Regex("""[^A-Za-z0-9\s]+""")
    private val MULTI_SPACE_REGEX = Regex("""\s+""")

    fun isUsefulPost(post: CommunityPost): Boolean {
        // Always keep interviews, jobs, and media posts
        if (post.isInterviewExperience || post.isJobPost || post.imagesList.isNotEmpty()) {
            return true
        }

        val titlePlain = HtmlUtils.htmlToPlainText(post.title)
        val bodyPlain = HtmlUtils.htmlToPlainText(
            post.postExcerpt?.takeIf { it.isNotBlank() } ?: post.content
        )

        val combined = listOf(titlePlain, bodyPlain)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
            .replace(HASHTAG_TOKEN_REGEX, " ")
            .replace(PUNCT_REGEX, " ")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
            .lowercase()

        if (combined.isBlank()) return false
        if (combined in JUNK_EXACT) return false
        if (JUNK_PREFIX_REGEX.matches(combined)) return false

        val words = combined.split(" ").filter { it.isNotBlank() }
        // Very short single/two/three-word filler posts
        if (combined.length < 18 && words.size <= 3) return false

        // Reject posts made entirely of greeting/test noise words (e.g. "hi hello test post")
        if (words.isNotEmpty() && words.all { NOISE_WORD_REGEX.matches(it) }) return false

        // Reject low-entropy keyboard mash (e.g. "aaaaaaaaaaaa")
        val uniqueAlphaNum = combined.filter { it.isLetterOrDigit() }.toSet()
        if (uniqueAlphaNum.size < 4) return false

        return true
    }
}
