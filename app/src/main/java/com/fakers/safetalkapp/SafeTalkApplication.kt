package com.fakers.safetalkapp

import android.app.Application
import com.fakers.safetalkapp.core.di.AppContainer
import com.fakers.safetalkapp.core.di.DefaultAppContainer

class SafeTalkApplication : Application() {
    val container: AppContainer by lazy { DefaultAppContainer(this) }
}
