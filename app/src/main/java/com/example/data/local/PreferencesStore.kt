package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BookmarkMentor
import com.example.data.model.BookmarkPost
import com.example.data.remote.NetworkClient
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gfgDataStore: DataStore<Preferences> by preferencesDataStore(name = "gfg_connect_prefs")

class PreferencesStore(private val context: Context) {

    private val moshi = NetworkClient.moshi
    private val postListAdapter = moshi.adapter<List<BookmarkPost>>(
        Types.newParameterizedType(List::class.java, BookmarkPost::class.java)
    )
    private val mentorListAdapter = moshi.adapter<List<BookmarkMentor>>(
        Types.newParameterizedType(List::class.java, BookmarkMentor::class.java)
    )

    private object Keys {
        val SAVED_HANDLE = stringPreferencesKey("saved_handle")
        val BOOKMARKED_POSTS = stringPreferencesKey("bookmarked_posts_json")
        val BOOKMARKED_MENTORS = stringPreferencesKey("bookmarked_mentors_json")
    }

    val savedHandleFlow: Flow<String> = context.gfgDataStore.data.map { prefs ->
        prefs[Keys.SAVED_HANDLE]?.trim()?.ifBlank { DEFAULT_HANDLE } ?: DEFAULT_HANDLE
    }

    val bookmarkedPostsFlow: Flow<List<BookmarkPost>> = context.gfgDataStore.data.map { prefs ->
        val raw = prefs[Keys.BOOKMARKED_POSTS] ?: return@map emptyList()
        runCatching { postListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }

    val bookmarkedMentorsFlow: Flow<List<BookmarkMentor>> = context.gfgDataStore.data.map { prefs ->
        val raw = prefs[Keys.BOOKMARKED_MENTORS] ?: return@map emptyList()
        runCatching { mentorListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }

    suspend fun saveHandle(handle: String) {
        val clean = handle.trim().removePrefix("@").lowercase()
        if (clean.isBlank()) return
        context.gfgDataStore.edit { prefs ->
            prefs[Keys.SAVED_HANDLE] = clean
        }
    }

    suspend fun toggleBookmarkPost(post: BookmarkPost): Boolean {
        var added = false
        context.gfgDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_POSTS]?.let {
                runCatching { postListAdapter.fromJson(it).orEmpty() }.getOrDefault(emptyList())
            }.orEmpty()
            val updated = if (current.any { it.id == post.id }) {
                added = false
                current.filterNot { it.id == post.id }
            } else {
                added = true
                listOf(post) + current
            }
            prefs[Keys.BOOKMARKED_POSTS] = postListAdapter.toJson(updated)
        }
        return added
    }

    suspend fun toggleBookmarkMentor(mentor: BookmarkMentor): Boolean {
        var added = false
        context.gfgDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_MENTORS]?.let {
                runCatching { mentorListAdapter.fromJson(it).orEmpty() }.getOrDefault(emptyList())
            }.orEmpty()
            val updated = if (current.any { it.handle.equals(mentor.handle, ignoreCase = true) }) {
                added = false
                current.filterNot { it.handle.equals(mentor.handle, ignoreCase = true) }
            } else {
                added = true
                listOf(mentor) + current
            }
            prefs[Keys.BOOKMARKED_MENTORS] = mentorListAdapter.toJson(updated)
        }
        return added
    }

    companion object {
        const val DEFAULT_HANDLE = "prakhardoneria"
    }
}
