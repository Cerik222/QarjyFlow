package kz.qarjyflow

import android.app.Application
import android.os.StrictMode
import kz.qarjyflow.di.AppContainer
import kz.qarjyflow.worker.RatesSyncWorker

class QarjyApp : Application() {

    /** lateinit: onCreate-те міндетті түрде толтырылады, сондықтан nullable емес. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) enableStrictMode()
        container = AppContainer(this)
        RatesSyncWorker.schedule(this)
    }

    /** StrictMode (14-дәріс): негізгі ағындағы диск/желі жұмысын Logcat-та көрсетеді. Тек debug. */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build()
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().detectActivityLeaks().penaltyLog().build()
        )
    }
}
