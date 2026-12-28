package vip.blackchapel.evenly

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import vip.blackchapel.evenly.data.platform.ForegroundActivity
import javax.inject.Inject

@HiltAndroidApp
class EvenlyApplication : Application() {
    @Inject lateinit var foregroundActivity: ForegroundActivity

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(foregroundActivity)
    }
}
