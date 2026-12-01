package com.potential.kmpuserlist.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.potential.kmpuserlist.di.desktopPlatformModule
import com.potential.kmpuserlist.di.sharedModules
import com.potential.kmpuserlist.features.user_list.sync.SyncScheduler
import org.koin.core.context.GlobalContext.get
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(sharedModules() + desktopPlatformModule())
    }

    get().get<SyncScheduler>().schedulePeriodic()

    application {
        Window(onCloseRequest = ::exitApplication, title = "KMP User List") {
            App()
        }
    }
}
