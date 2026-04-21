package com.studytounlock.ui

import android.content.Intent

fun Intent.withNewTask(): Intent = apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
