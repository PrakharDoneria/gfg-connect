package com.example.util

import com.example.data.model.CommunityPost

object PostQualityFilter {

    private val JUNK_EXACT = setOf(
        "hi", "hii", "hiii", "hiiii", "hy", "hlo", "helo", "hello", "helloo", "hellooo",
        "hey", "heyy", "heyyy", "hola", "namaste", "yo", "sup", "wassup", "whatsup",
        "gm", "gn", "good morning", "good evening", "good afternoon", "good night",
        "test", "testing", "test post", "testing post", "just testing", "sample",
        "demo", "check", "checking", "trial", "dummy", "temp", "tmp", "tet", "tst", "tset",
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
        """^(hi+|he+y+|he+llo+|test(ing)?|tet+|tst+|tset|check(ing)?|demo+|sample+|asdf+|qwert+y+|zxcv+|ok(ay)?|good\s+(morning|night|evening|afternoon)|namaste|gm|gn)[\s!.,?~]*$""",
        RegexOption.IGNORE_CASE,
    )

    private val NOISE_WORD_REGEX = Regex(
        """^(hi+|he+y+|he+l+o+|hlo|hy|yo|sup|test(ing)?s*|tet+s*|tst+|tset|teat|tast|tes+|bro|all|everyone|guys|friends|sir|mam|there|world|post|posts|just|for|a|an|the|to|of|and|in|on|is|it|this|that|my|first|new|again|here|now|ok|okay|kk+|gm|gn|please|plz|ignore|check(ing)?|chk|sample+|sampl|demo+|dem|dummy|trial|temp|tmp|random|word|words|text|texts|msg|message|something|anything|nothing|blah+|foo|bar|baz|lorem|ipsum|asdf+|qwert+y+|zxcv+|abc+|xyz+|123+|haha+|lol+|bruh|bye+|good|nice|cool|great|yes|no)$""",
        RegexOption.IGNORE_CASE,
    )

    private val REPEATED_CHAR_REGEX = Regex("""(.)\1{3,}""")
    private val VOWEL_REGEX = Regex("""[aeiouy]""", RegexOption.IGNORE_CASE)
    private val LONG_CONSONANT_CLUSTER_REGEX = Regex("""[bcdfghjklmnpqrstvwxz]{5,}""", RegexOption.IGNORE_CASE)

    private val ALLOWED_CONSONANT_ACRONYMS = setOf(
        "html", "css", "sql", "jvm", "jdk", "xml", "php", "tcp", "udp", "dns", "ssl", "tls",
        "ssh", "cli", "sdk", "api", "cpp", "dsa", "dbms", "sde", "swe", "oop", "oops", "mvc",
        "mvvm", "rest", "json", "yaml", "http", "https", "grpc", "aws", "gcp", "npm", "npx",
        "git", "curl", "ml", "ai", "dl", "nlp", "llm", "cv", "rag", "cnn", "rnn", "gpu",
        "cpu", "ram", "rom", "ssd", "hdd", "os", "cn", "toc", "coa", "bfs", "dfs", "dp",
        "bst", "avl", "lca", "gcd", "lcm", "xor", "mcq", "pyq", "cgpa", "ctc", "lpa", "oa",
        "hr", "vp", "pm", "qa", "ui", "ux", "tcs", "hcl", "ibm", "hp", "amd", "wfh", "wfo",
        "blr", "hyd", "del", "pnq", "gfg", "srm", "vit", "nit", "iit", "iiit", "jwt", "mvc",
        "src", "std", "int", "str", "ptr", "cmd", "cfg", "env", "ssh", "ftp", "smtp", "pdf",
        "png", "jpg", "svg", "gif", "webp", "utf", "ascii", "k8s", "ci", "cd", "pr", "mr",
    )

    private val HASHTAG_TOKEN_REGEX = Regex("""#[A-Za-z0-9_]+""")
    private val PUNCT_REGEX = Regex("""[^A-Za-z0-9\s]+""")
    private val MULTI_SPACE_REGEX = Regex("""\s+""")

    fun isUsefulPost(post: CommunityPost): Boolean {
        // Always keep structured job postings
        if (post.isJobPost) return true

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

        // Keep genuine interview experiences and media posts as long as they aren't empty/test spam
        if (post.isInterviewExperience && combined.length >= 20) {
            return !isMostlyNoiseOrGibberish(combined, post.authorName, strict = false)
        }
        if (post.imagesList.isNotEmpty() && combined.length >= 16) {
            return !isMostlyNoiseOrGibberish(combined, post.authorName, strict = false)
        }

        if (combined.isBlank()) return false
        if (combined in JUNK_EXACT) return false
        if (JUNK_PREFIX_REGEX.matches(combined)) return false

        val words = combined.split(" ").filter { it.isNotBlank() }
        // Require real substance for community text-only posts
        if (combined.length < 24 || words.size < 4) return false

        // Reject low-entropy keyboard mash (e.g. "aaaaaaaaaaaa")
        val uniqueAlphaNum = combined.filter { it.isLetterOrDigit() }.toSet()
        if (uniqueAlphaNum.size < 6) return false

        if (isMostlyNoiseOrGibberish(combined, post.authorName, strict = true)) return false

        return true
    }

    private fun isMostlyNoiseOrGibberish(combined: String, authorName: String, strict: Boolean): Boolean {
        val words = combined.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return true

        // 1. All words are greetings/tests/filler words (e.g. "hello tet test random words")
        val noiseCount = words.count { NOISE_WORD_REGEX.matches(it) }
        val nonNoiseWords = words.filterNot { NOISE_WORD_REGEX.matches(it) }
        if (nonNoiseWords.isEmpty()) return true
        if (strict && nonNoiseWords.size < 2) return true
        if (strict && noiseCount.toFloat() / words.size >= 0.55f) return true

        // 2. Excessively repeated words (e.g. "test test hello test hello")
        val uniqueWords = words.toSet()
        if (words.size >= 4 && uniqueWords.size.toFloat() / words.size < 0.55f) return true

        // 3. Keyboard mash / gibberish detection
        val gibberishCount = nonNoiseWords.count { isGibberishToken(it) }
        if (strict && gibberishCount.toFloat() / nonNoiseWords.size >= 0.45f) return true
        if (words.size <= 6 && gibberishCount >= 2) return true

        // 4. Repeated-name dummy accounts posting short/filler texts (e.g. "islam islam")
        val authorParts = authorName.trim().lowercase().split(MULTI_SPACE_REGEX).filter { it.isNotBlank() }
        val hasDuplicateAuthorName = authorParts.size >= 2 && authorParts.distinct().size == 1
        if (hasDuplicateAuthorName && nonNoiseWords.size < 5) return true

        return false
    }

    private fun isGibberishToken(token: String): Boolean {
        if (token in ALLOWED_CONSONANT_ACRONYMS) return false
        if (token.all { it.isDigit() }) return token.length >= 6
        if (REPEATED_CHAR_REGEX.containsMatchIn(token)) return true
        val lettersOnly = token.filter { it.isLetter() }
        if (lettersOnly.length >= 4 && !VOWEL_REGEX.containsMatchIn(lettersOnly)) return true
        if (LONG_CONSONANT_CLUSTER_REGEX.containsMatchIn(lettersOnly)) return true
        return false
    }
}
