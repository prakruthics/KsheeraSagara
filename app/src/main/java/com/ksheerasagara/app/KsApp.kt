package com.ksheerasagara.app

import android.app.Application
import com.ksheerasagara.app.data.AppDatabase

class KsApp : Application() {
    val db by lazy { AppDatabase.get(this) }
    companion object { lateinit var instance: KsApp }
    override fun onCreate() { super.onCreate(); instance = this }
}
