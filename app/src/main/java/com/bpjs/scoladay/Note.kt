package com.bpjs.scoladay

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Note(
    val id: Int,
    val type: String,
    var title: String,
    var note: String,
    var subject: String,
    var category: String,
    var due_date: String,
    var is_marked: Int,
    var is_done: Int,
    var image_url: String
) : Parcelable