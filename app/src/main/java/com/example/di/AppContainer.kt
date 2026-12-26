package com.example.di

import android.content.Context
import com.example.data.local.PreferencesStore
import com.example.data.remote.NetworkClient
import com.example.data.repository.GfgRepository

class AppContainer(context: Context) {
    val preferencesStore = PreferencesStore(context.applicationContext)
    val repository = GfgRepository(NetworkClient.gfgApi)
}
