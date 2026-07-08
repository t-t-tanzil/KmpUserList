package com.potential.kmpuserlist.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.potential.kmpuserlist.core.di.desktopPlatformModule
import com.potential.kmpuserlist.core.di.sharedModules
import com.potential.kmpuserlist.core.worker.SyncScheduler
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
