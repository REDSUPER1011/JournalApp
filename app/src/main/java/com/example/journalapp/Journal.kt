package com.example.journalapp

import com.google.firebase.Timestamp

data class Journal(
    var title: String = "",
    var thought: String = "",
    var imageUrl: String = "",
    var userId: String = "",
    var timeAdded: Timestamp? = null,
    var userName: String = ""
)