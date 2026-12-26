package com.example.data.repository

import com.example.data.model.CommentsResponse
import com.example.data.model.CommunityPost
import com.example.data.model.FeedResponse
import com.example.data.model.MentorsResponse
import com.example.data.model.PostComment
import com.example.data.model.SolvedProblem
import com.example.data.model.SolvedProblemsSummary
import com.example.data.model.SubmissionsHeatmapData
import com.example.data.model.SubmissionsRequest
import com.example.data.model.UserArticlesResponse
import com.example.data.remote.GfgApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

import java.util.concurrent.ConcurrentHashMap

class GfgRepository(private val api: GfgApiService) {

    // Thread-safe in-memory cache of posts & mentors for instant detail navigation
    private val postCache = ConcurrentHashMap<Long, CommunityPost>()
    private val mentorCache = ConcurrentHashMap<String, com.example.data.model.MentorProfile>()

    fun getCachedPost(id: Long): CommunityPost? = postCache[id]

    fun cachePosts(posts: List<CommunityPost>) {
        posts.forEach { cachePost(it) }
    }

    fun getCachedMentor(handle: String): com.example.data.model.MentorProfile? =
        mentorCache[handle.lowercase()]

    fun cacheMentors(mentors: List<com.example.data.model.MentorProfile>) {
        mentors.forEach { mentorCache[it.handle.lowercase()] = it }
    }

    fun cachePost(post: CommunityPost) {
        val existing = postCache[post.id]
        // Never let a stripped feed copy overwrite a cached post that carries full jobDetails.
        if (existing?.jobDetails != null && post.jobDetails == null) {
            return
        }
        postCache[post.id] = post
    }

    suspend fun findJobPostById(postId: Long): Result<CommunityPost?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cached = postCache[postId]
                if (cached?.jobDetails != null) return@runCatching cached

                // Search the hire1 jobs feed across up to 6 pages to recover full jobDetails.
                for (page in 1..6) {
                    val res = api.getJobsFeed(fetchType = "posts", page = page)
                    cachePosts(res.results)
                    res.results.firstOrNull { it.id == postId }?.let { found ->
                        return@runCatching found
                    }
                    if (res.next.isNullOrBlank() || res.results.isEmpty()) break
                }

                // Fall back to curated/paginated feed if it was a community job announcement.
                val v2 = runCatching { api.getCommunityFeed(comment = 1) }.getOrNull()
                if (v2 != null) {
                    cachePosts(v2.results)
                    v2.results.firstOrNull { it.id == postId }?.let { return@runCatching it }
                }

                postCache[postId]
            }
        }

    suspend fun fetchCommunityFeed(): Result<FeedResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getCommunityFeed(comment = 1)
                cachePosts(res.results)
                res
            }
        }

    suspend fun fetchTrendingFeed(page: Int): Result<FeedResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getTrendingFeed(page = page)
                cachePosts(res.results)
                res
            }
        }

    suspend fun fetchPaginatedFeed(page: Int): Result<FeedResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getPaginatedFeed(page = page)
                cachePosts(res.results)
                res
            }
        }

    suspend fun fetchPostComments(postId: Long): Result<List<PostComment>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res: CommentsResponse = api.getPostComments(postId = postId)
                res.results
                    .filterNot { it.isDeleted }
                    .sortedWith(
                        compareByDescending<PostComment> { it.isPinned || it.byModerator }
                            .thenByDescending { it.votes }
                    )
            }
        }

    suspend fun fetchMentors(page: Int = 1): Result<MentorsResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getMentorsFeed(page = page)
                cacheMentors(res.results)
                res
            }
        }

    suspend fun searchMentors(query: String, page: Int = 1): Result<MentorsResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.searchMentors(query = query.trim(), page = page)
                cacheMentors(res.results)
                res
            }
        }

    suspend fun fetchJobsFeed(page: Int = 1): Result<FeedResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getJobsFeed(fetchType = "posts", page = page)
                cachePosts(res.results)
                res
            }
        }

    suspend fun fetchUserPosts(handle: String, page: Int = 1): Result<FeedResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getUserPosts(handle = handle.trim().removePrefix("@"), page = page)
                cachePosts(res.results)
                res
            }
        }

    suspend fun fetchUserArticles(
        handle: String,
        pageNum: Int = 1,
        pageSize: Int = 10,
    ): Result<UserArticlesResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                api.getUserArticles(
                    handle = handle.trim().removePrefix("@"),
                    pageNum = pageNum,
                    pageSize = pageSize,
                )
            }
        }

    suspend fun fetchSolvedProblems(handle: String): Result<SolvedProblemsSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanHandle = handle.trim().removePrefix("@")
                val raw = api.getPracticeSubmissionsRaw(
                    SubmissionsRequest(
                        handle = cleanHandle,
                        requestType = "",
                        year = "",
                        month = "",
                    )
                ).use { it.string() }

                val root = JSONObject(raw)
                val status = root.optString("status", "error")
                val resultObj = root.optJSONObject("result")

                val problems = mutableListOf<SolvedProblem>()
                val difficultyCounts = linkedMapOf<String, Int>()
                val languageCounts = mutableMapOf<String, Int>()

                val orderedDiffs = listOf("School", "Basic", "Easy", "Medium", "Hard")

                if (resultObj != null) {
                    val allKeys = mutableListOf<String>()
                    orderedDiffs.forEach { if (resultObj.has(it)) allKeys.add(it) }
                    val iter = resultObj.keys()
                    while (iter.hasNext()) {
                        val k = iter.next()
                        if (k !in allKeys) allKeys.add(k)
                    }

                    for (diffKey in allKeys) {
                        val bucket = resultObj.optJSONObject(diffKey) ?: continue
                        var count = 0
                        val pKeys = bucket.keys()
                        while (pKeys.hasNext()) {
                            val pid = pKeys.next()
                            val pObj = bucket.optJSONObject(pid) ?: continue
                            val slug = pObj.optString("slug", "")
                            val pname = pObj.optString("pname", "Unnamed Problem")
                            val lang = pObj.optString("lang", "code").ifBlank { "code" }
                            val subtime = pObj.optString("user_subtime", "")
                            problems.add(
                                SolvedProblem(
                                    id = pid,
                                    difficulty = diffKey,
                                    slug = slug,
                                    pname = pname,
                                    lang = lang,
                                    userSubtime = subtime,
                                )
                            )
                            languageCounts[lang] = (languageCounts[lang] ?: 0) + 1
                            count++
                        }
                        if (count > 0) {
                            difficultyCounts[diffKey] = count
                        }
                    }
                }

                // Most recently solved first
                problems.sortByDescending { it.userSubtime }

                val sortedLangs = languageCounts.entries
                    .sortedByDescending { it.value }
                    .map { it.key to it.value }

                SolvedProblemsSummary(
                    status = status,
                    problems = problems,
                    countsByDifficulty = difficultyCounts,
                    countsByLanguage = sortedLangs,
                )
            }
        }

    suspend fun fetchSubmissionsHeatmap(
        handle: String,
        year: String,
        month: String = "",
    ): Result<SubmissionsHeatmapData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanHandle = handle.trim().removePrefix("@")
                val requestType = if (month.isBlank()) {
                    "getYearwiseUserSubmissions"
                } else {
                    "getMonthwiseUserSubmissions"
                }
                val raw = api.getPracticeSubmissionsRaw(
                    SubmissionsRequest(
                        handle = cleanHandle,
                        requestType = requestType,
                        year = year,
                        month = month,
                    )
                ).use { it.string() }

                val root = JSONObject(raw)
                val status = root.optString("status", "error")
                val resultObj = root.optJSONObject("result")
                val daily = linkedMapOf<String, Int>()
                var total = 0
                if (resultObj != null) {
                    val keys = resultObj.keys()
                    while (keys.hasNext()) {
                        val dateKey = keys.next()
                        val count = resultObj.optInt(dateKey, 0)
                        if (count > 0) {
                            daily[dateKey] = count
                            total += count
                        }
                    }
                }

                val reportedCount = if (month.isNotBlank() && root.has("count")) {
                    root.optInt("count", total)
                } else {
                    total
                }

                SubmissionsHeatmapData(
                    status = status,
                    year = year,
                    month = month,
                    dailyCounts = daily,
                    totalSubmissions = maxOf(total, reportedCount),
                    activeDays = daily.size,
                )
            }
        }
}
