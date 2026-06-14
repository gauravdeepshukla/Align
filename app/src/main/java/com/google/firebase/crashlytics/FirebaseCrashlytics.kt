package com.google.firebase.crashlytics

/**
 * A local high-fidelity stub of FirebaseCrashlytics.
 * This satisfies code references in FirebaseSyncService while avoiding runtime crashes
 * caused by the missing Crashlytics Gradle build ID in automated runner/builder preview builds.
 */
class FirebaseCrashlytics private constructor() {
    companion object {
        private val INSTANCE = FirebaseCrashlytics()

        @JvmStatic
        fun getInstance(): FirebaseCrashlytics {
            return INSTANCE
        }
    }

    fun setUserId(userId: String) {
        android.util.Log.d("CrashlyticsMock", "setUserId: $userId")
    }

    fun setCustomKey(key: String, value: String) {
        android.util.Log.d("CrashlyticsMock", "setCustomKey: $key = $value")
    }

    fun setCustomKey(key: String, value: Boolean) {
        android.util.Log.d("CrashlyticsMock", "setCustomKey: $key = $value")
    }

    fun setCustomKey(key: String, value: Int) {
        android.util.Log.d("CrashlyticsMock", "setCustomKey: $key = $value")
    }

    fun log(message: String) {
        android.util.Log.d("CrashlyticsMock", "log: $message")
    }

    fun recordException(throwable: Throwable) {
        android.util.Log.e("CrashlyticsMock", "Logged exception: ${throwable.message}", throwable)
    }
}
