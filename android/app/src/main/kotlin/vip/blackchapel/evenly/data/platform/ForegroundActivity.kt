package vip.blackchapel.evenly.data.platform

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/** The activity on screen, for system dialogs that must open over it. */
@Singleton
class ForegroundActivity @Inject constructor() : Application.ActivityLifecycleCallbacks {
    private var reference: WeakReference<Activity>? = null

    val current: Activity? get() = reference?.get()

    override fun onActivityResumed(activity: Activity) {
        reference = WeakReference(activity)
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (current === activity) reference = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
}
