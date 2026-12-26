package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// --- API #1 & #4: Community Posts ---

@JsonClass(generateAdapter = true)
data class FeedResponse(
    val count: Int? = null,
    val next: String? = null,
    val previous: String? = null,
    val results: List<CommunityPost> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CommunityPost(
    val id: Long = 0L,
    val title: String = "",
    val slug: String? = null,
    val content: String = "",
    @Json(name = "post_type") val postType: Int = 0,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "last_updated_at") val lastUpdatedAt: String? = null,
    @Json(name = "post_status") val postStatus: Int? = null,
    @Json(name = "like_count") val likeCount: Int = 0,
    @Json(name = "published_at") val publishedAt: String? = null,
    @Json(name = "is_user_anonymous") val isUserAnonymous: Boolean = false,
    @Json(name = "experience_type") val experienceType: String? = null,
    @Json(name = "user_details") val userDetails: PostUserDetails? = null,
    @Json(name = "post_excerpt") val postExcerpt: String? = null,
    @Json(name = "comment_count") val commentCount: Int = 0,
    @Json(name = "comment_status") val commentStatus: Int? = null,
    @Json(name = "hashtag_color") val hashtagColor: String? = null,
    @Json(name = "is_experience_post") val isExperiencePost: Boolean = false,
    @Json(name = "images_list") val imagesList: List<String> = emptyList(),
    @Json(name = "contri_post_id") val contriPostId: Long? = null,
    @Json(name = "job_details") val jobDetails: JobDetails? = null,
) {
    val isJobPost: Boolean
        get() = jobDetails != null || postType == 7

    val isInterviewExperience: Boolean
        get() = isExperiencePost ||
            experienceType.equals("InterviewExperiences", ignoreCase = true) ||
            postType == 5

    val displayDate: String
        get() = publishedAt ?: createdAt ?: ""

    val authorName: String
        get() = if (isUserAnonymous) "Anonymous" else userDetails?.name?.ifBlank { "GfG Member" } ?: "GfG Member"

    val authorHandle: String?
        get() = if (isUserAnonymous) null else userDetails?.handle?.takeIf { it.isNotBlank() }

    val shareUrl: String
        get() {
            val safeSlug = slug?.trim()?.takeIf { it.isNotEmpty() }
            return if (safeSlug != null) {
                "https://www.geeksforgeeks.org/community/post/$id/$safeSlug/"
            } else {
                "https://www.geeksforgeeks.org/community/post/$id/"
            }
        }
}

@JsonClass(generateAdapter = true)
data class PostUserDetails(
    val handle: String? = null,
    val name: String? = null,
    @Json(name = "profile_img") val profileImg: String? = null,
    @Json(name = "bio_snippet") val bioSnippet: String? = null,
    @Json(name = "user_headline") val userHeadline: String? = null,
    @Json(name = "is_connect_expert") val isConnectExpert: String? = null,
)

// --- Jobs Updates (hire1 feed & post_type = 7) ---

@JsonClass(generateAdapter = true)
data class JobDetails(
    @Json(name = "job_id") val jobId: String? = null,
    val organization: JobOrganization? = null,
    val slug: String? = null,
    val role: String? = null,
    val location: List<String> = emptyList(),
    val salary: String? = null,
    val experience: String? = null,
    @Json(name = "last_apply_date") val lastApplyDate: String? = null,
    @Json(name = "last_apply_date_display") val lastApplyDateDisplay: String? = null,
    val description: String? = null,
    @Json(name = "job_type") val jobType: String? = null,
    val designation: JobDesignation? = null,
    @Json(name = "experience_level") val experienceLevel: String? = null,
    @Json(name = "employment_type") val employmentType: String? = null,
    val status: String? = null,
    @Json(name = "job_posted_on") val jobPostedOn: String? = null,
    @Json(name = "apply_link") val applyLink: String? = null,
    @Json(name = "location_type") val locationType: String? = null,
    val skills: List<String> = emptyList(),
    @Json(name = "publish_date") val publishDate: String? = null,
    val hashtags: String? = null,
) {
    val displayTitle: String
        get() = designation?.text?.trim()?.takeIf { it.isNotBlank() }
            ?: role?.trim()?.takeIf { it.isNotBlank() }
            ?: slug?.replace("-", " ")?.replaceFirstChar { it.uppercaseChar() }
            ?: "Job Opening"

    val companyName: String
        get() = organization?.name?.trim()?.takeIf { it.isNotBlank() } ?: "Company"
}

@JsonClass(generateAdapter = true)
data class JobOrganization(
    val id: Long? = null,
    val name: String? = null,
    val logo: String? = null,
    val website: String? = null,
    val about: String? = null,
)

@JsonClass(generateAdapter = true)
data class JobDesignation(
    val text: String? = null,
)

// --- API #2: Post Comments ---

@JsonClass(generateAdapter = true)
data class CommentsResponse(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<PostComment> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PostComment(
    val id: String = "",
    @Json(name = "comment_id") val commentId: String? = null,
    val text: String = "",
    @Json(name = "post_id") val postId: String? = null,
    @Json(name = "up_votes") val upVotes: Int = 0,
    @Json(name = "down_votes") val downVotes: Int = 0,
    val votes: Int = 0,
    @Json(name = "is_pinned") val isPinned: Boolean = false,
    @Json(name = "is_deleted") val isDeleted: Boolean = false,
    @Json(name = "total_replies") val totalReplies: Int = 0,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "by_moderator") val byModerator: Boolean = false,
    @Json(name = "is_resolved") val isResolved: Boolean = false,
    @Json(name = "user_handle") val userHandle: String? = null,
    @Json(name = "user_name") val userName: String? = null,
    @Json(name = "profile_img_id") val profileImgId: String? = null,
) {
    val avatarUrl: String?
        get() = profileImgId?.takeIf { it.isNotBlank() }?.let {
            "https://media.geeksforgeeks.org/auth/profile/$it"
        }

    val isHighlighted: Boolean
        get() = isPinned || byModerator
}

// --- API #3: Mentors Explore Feed ---

@JsonClass(generateAdapter = true)
data class MentorsResponse(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<MentorProfile> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MentorProfile(
    val handle: String = "",
    val name: String = "",
    val bio: String? = null,
    val headline: String? = null,
    @Json(name = "profile_image_url") val profileImageUrl: String? = null,
    @Json(name = "linkedin_link") val linkedinLink: String? = null,
    @Json(name = "current_price") val currentPrice: Double? = null,
    @Json(name = "current_dollar_price") val currentDollarPrice: Double? = null,
    val rating: Double? = null,
    @Json(name = "verification_status") val verificationStatus: String? = null,
    val experience: String? = null,
    @Json(name = "usual_weekdays_online_time") val usualWeekdaysOnlineTime: String? = null,
    @Json(name = "usual_weekend_online_time") val usualWeekendOnlineTime: String? = null,
    val expertise: List<MentorTag> = emptyList(),
    val offering: List<MentorTag> = emptyList(),
    @Json(name = "session_count") val sessionCount: Int = 0,
    @Json(name = "experience_detail") val experienceDetail: List<MentorExperience> = emptyList(),
    val qualification: List<MentorQualification> = emptyList(),
    @Json(name = "total_rated_session") val totalRatedSession: Int = 0,
    val status: String? = null,
) {
    val isOnline: Boolean
        get() = status.equals("online", ignoreCase = true)

    val isVerified: Boolean
        get() = verificationStatus.equals("verified", ignoreCase = true)

    val formattedInrPrice: String
        get() {
            val p = currentPrice ?: return "Free"
            return if (p <= 0.0) "Free" else if (p % 1.0 == 0.0) "₹${p.toInt()}" else "₹$p"
        }

    val formattedUsdPrice: String?
        get() {
            val p = currentDollarPrice ?: return null
            if (p <= 0.0) return null
            return if (p % 1.0 == 0.0) "$${p.toInt()}" else "$$p"
        }

    val formattedExperience: String?
        get() {
            val months = experience?.toIntOrNull() ?: return experience?.takeIf { it.isNotBlank() }
            if (months <= 0) return null
            val years = months / 12
            val rem = months % 12
            return when {
                years > 0 && rem > 0 -> "${years}y ${rem}m exp"
                years > 0 -> "${years}+ yrs exp"
                else -> "${rem}m exp"
            }
        }
}

@JsonClass(generateAdapter = true)
data class MentorTag(
    val id: Int = 0,
    val name: String = "",
)

@JsonClass(generateAdapter = true)
data class MentorExperience(
    val designation: String? = null,
    val name: String? = null,
    @Json(name = "start_date") val startDate: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "current_working_here") val currentWorkingHere: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class MentorQualification(
    val name: String? = null,
    val institution: String? = null,
    val specialization: String? = null,
    val graduationYear: String? = null,
    val precentage: String? = null,
    val index: Int? = null,
) {
    val displayDegree: String
        get() = listOfNotNull(
            name?.takeIf { it.isNotBlank() },
            specialization?.takeIf { it.isNotBlank() },
        ).joinToString(" • ").ifBlank { "Degree" }
}

// --- API #5: User Published Articles ---

@JsonClass(generateAdapter = true)
data class UserArticlesResponse(
    val status: Boolean = false,
    val data: UserArticlesData? = null,
    val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserArticlesData(
    @Json(name = "total_article_count") val totalArticleCount: Int = 0,
    val page: Int = 1,
    val results: Int = 0,
    val data: List<UserArticle> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class UserArticle(
    @Json(name = "post_id") val postId: String = "",
    val title: String = "",
    val url: String = "",
    @Json(name = "last_updated_at") val lastUpdatedAt: String? = null,
    @Json(name = "view_count") val viewCount: Int = 0,
    @Json(name = "like_count") val likeCount: Int = 0,
    @Json(name = "display_author") val displayAuthor: Int? = null,
    @Json(name = "article_tags") val articleTags: List<ArticleTag> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ArticleTag(
    @Json(name = "tag_name") val tagName: String = "",
    @Json(name = "tag_link") val tagLink: String? = null,
)

// --- API #6 & #7: Practice Submissions ---

@JsonClass(generateAdapter = true)
data class SubmissionsRequest(
    val handle: String,
    val requestType: String = "",
    val year: String = "",
    val month: String = "",
)

data class SolvedProblem(
    val id: String,
    val difficulty: String,
    val slug: String,
    val pname: String,
    val lang: String,
    val userSubtime: String,
) {
    val problemUrl: String
        get() = if (slug.isNotBlank()) "https://www.geeksforgeeks.org/problems/$slug/1" else "https://www.geeksforgeeks.org/"
}

data class SolvedProblemsSummary(
    val status: String,
    val problems: List<SolvedProblem>,
    val countsByDifficulty: Map<String, Int>,
    val countsByLanguage: List<Pair<String, Int>>,
) {
    val totalSolved: Int get() = problems.size
}

data class SubmissionsHeatmapData(
    val status: String,
    val year: String,
    val month: String,
    val dailyCounts: Map<String, Int>,
    val totalSubmissions: Int,
    val activeDays: Int,
)

// --- Local Bookmarks ---

@JsonClass(generateAdapter = true)
data class BookmarkPost(
    val id: Long,
    val title: String,
    val authorName: String,
    val authorHandle: String?,
    val isAnonymous: Boolean,
    val isInterview: Boolean,
    val excerpt: String,
    val publishedAt: String,
    val savedAt: Long = System.currentTimeMillis(),
    val content: String = "",
    val slug: String? = null,
    val authorImageUrl: String? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val imagesList: List<String> = emptyList(),
) {
    fun toCommunityPost(): CommunityPost = CommunityPost(
        id = id,
        title = title,
        slug = slug,
        content = content.ifBlank { excerpt },
        postType = if (isInterview) 5 else 4,
        publishedAt = publishedAt,
        likeCount = likeCount,
        commentCount = commentCount,
        isUserAnonymous = isAnonymous,
        experienceType = if (isInterview) "InterviewExperiences" else null,
        isExperiencePost = isInterview,
        postExcerpt = excerpt,
        imagesList = imagesList,
        userDetails = PostUserDetails(
            handle = authorHandle,
            name = authorName,
            profileImg = authorImageUrl,
        ),
    )

    companion object {
        fun fromPost(post: CommunityPost, excerptText: String): BookmarkPost = BookmarkPost(
            id = post.id,
            title = post.title,
            authorName = post.authorName,
            authorHandle = post.authorHandle,
            isAnonymous = post.isUserAnonymous,
            isInterview = post.isInterviewExperience,
            excerpt = excerptText,
            publishedAt = post.displayDate,
            content = post.content,
            slug = post.slug,
            authorImageUrl = post.userDetails?.profileImg,
            likeCount = post.likeCount,
            commentCount = post.commentCount,
            imagesList = post.imagesList,
        )
    }
}

@JsonClass(generateAdapter = true)
data class BookmarkMentor(
    val handle: String,
    val name: String,
    val headline: String,
    val profileImageUrl: String?,
    val rating: Double?,
    val priceDisplay: String,
    val isVerified: Boolean,
    val savedAt: Long = System.currentTimeMillis(),
)

enum class FeedFilter(val label: String) {
    ALL("All"),
    INTERVIEWS("Interviews"),
    COMMUNITY("Community"),
}

enum class ProfileTab(val label: String) {
    POSTS("Posts"),
    ARTICLES("Articles"),
    PRACTICE("Practice"),
    SAVED("Saved"),
}

enum class PublicUserTab(val label: String) {
    POSTS("Posts"),
    ARTICLES("Articles"),
    PRACTICE("Practice"),
}
