package com.example.data.remote

import com.example.data.model.CommentsResponse
import com.example.data.model.FeedResponse
import com.example.data.model.MentorsResponse
import com.example.data.model.SubmissionsRequest
import com.example.data.model.UserArticlesResponse
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GfgApiService {

    // API #1: Community & Interview Experiences Feed (latest curated 12)
    @GET("https://communityapi.geeksforgeeks.org/v2/post/feed/")
    suspend fun getCommunityFeed(
        @Query("comment") comment: Int = 1,
    ): FeedResponse

    // API #1b: Real paginated Trending Community Feed (135+ curated posts, clean pagination)
    @GET("https://communityapi.geeksforgeeks.org/post/trending/")
    suspend fun getTrendingFeed(
        @Query("page") page: Int = 1,
    ): FeedResponse

    // API #1c: Legacy paginated Community Feed endpoint
    @GET("https://communityapi.geeksforgeeks.org/post/feed/")
    suspend fun getPaginatedFeed(
        @Query("page") page: Int = 1,
    ): FeedResponse

    // API #2: Post Comments
    @GET("https://commentapi.geeksforgeeks.org/api/v1/5/comment/community_post_{postId}")
    suspend fun getPostComments(
        @Path("postId") postId: Long,
        @Query("fetch_by") fetchBy: String = "post_id",
        @Query("page") page: Int = 1,
    ): CommentsResponse

    // API #3: Mentors Explore Feed
    @GET("https://connectapi.geeksforgeeks.org/explorefeed/")
    suspend fun getMentorsFeed(
        @Query("page") page: Int = 1,
    ): MentorsResponse

    // API #3b: Mentor Search API
    @GET("https://connectapi.geeksforgeeks.org/mentor/search/")
    suspend fun searchMentors(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
    ): MentorsResponse

    // API #8: GfG Jobs Updates Feed (hire1)
    @GET("https://communityapi.geeksforgeeks.org/post/user/hire1/")
    suspend fun getJobsFeed(
        @Query("fetch_type") fetchType: String = "posts",
        @Query("page") page: Int = 1,
    ): FeedResponse

    // API #4: User Community Posts
    @GET("https://communityapi.geeksforgeeks.org/post/user/{handle}/")
    suspend fun getUserPosts(
        @Path("handle") handle: String,
        @Query("fetch_type") fetchType: String = "posts",
        @Query("page") page: Int = 1,
    ): FeedResponse

    // API #5: User Published Articles
    @GET("https://authapi.geeksforgeeks.org/api-get/user-articles/")
    suspend fun getUserArticles(
        @Query("handle") handle: String,
        @Query("ordering") ordering: String = "desc",
        @Query("article_type") articleType: String = "articles",
        @Query("page_num") pageNum: Int = 1,
        @Query("page_size") pageSize: Int = 10,
    ): UserArticlesResponse

    // API #6 & #7: Practice Submissions (Solved Problems, Yearwise Heatmap, Monthwise Stats)
    @POST("https://practiceapi.geeksforgeeks.org/api/v1/user/problems/submissions/")
    suspend fun getPracticeSubmissionsRaw(
        @Body body: SubmissionsRequest,
    ): ResponseBody
}
