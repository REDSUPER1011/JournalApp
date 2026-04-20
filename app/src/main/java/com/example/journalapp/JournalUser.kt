package com.example.journalapp

import android.app.Application

class JournalUser : Application() {
    var username: String? = null
    var userID: String? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        private var _instance: JournalUser? = null

        var instance: JournalUser?
            get() = _instance
            private set(value) {
                _instance = value
            }
    }
}
