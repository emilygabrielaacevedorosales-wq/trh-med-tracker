# ProGuard Rules for TRH Med Tracker

# Hilt
-keep class dagger.hilt.** { *; }
-keep class com.trh.medtracker.di.** { *; }
-keep @interface dagger.hilt.** { *; }
-dontwarn dagger.hilt.**

# Room
-keep class androidx.room.** { *; }
-keep class com.trh.medtracker.data.local.entity.** { *; }
-keep class com.trh.medtracker.data.local.dao.** { *; }
-keep class com.trh.medtracker.data.local.database.** { *; }
-keep class com.trh.medtracker.data.local.converter.** { *; }

# Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }
-dontwarn kotlinx.serialization.**

# Retrofit / OkHttp
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

# ML Kit
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Coil
-keep class coil.** { *; }
-dontwarn coil.**

# Coroutines
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Biometric
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**

# Security Crypto
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**

# WorkManager
-keep class androidx.work.** { *; }
-dontwarn androidx.work.**

# DataStore
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

# Navigation
-keep class androidx.navigation.** { *; }
-dontwarn androidx.navigation.**

# ThreeTenBP
-keep class org.threeten.bp.** { *; }
-dontwarn org.threeten.bp.**

# Timber
-keep class timber.log.** { *; }
-dontwarn timber.log.**

# Keep model classes
-keep class com.trh.medtracker.domain.model.** { *; }
-keep class com.trh.medtracker.data.remote.github.model.** { *; }
-keep class com.trh.medtracker.data.remote.ocr.** { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep @Entity classes
-keep @androidx.room.Entity class * { *; }

# Keep @Dao interfaces
-keep @androidx.room.Dao interface * { *; }

# Keep @Database
-keep @androidx.room.Database class * { *; }

# Keep @TypeConverters
-keep @androidx.room.TypeConverters class * { *; }

# Keep Hilt Entry Points
-keep @dagger.hilt.EntryPoint interface * { *; }

# Keep Hilt Android Entry Points
-keep @dagger.hilt.android.EntryPointAccessors class * { *; }

# Keep Hilt Components
-keep @dagger.hilt.components.* interface * { *; }

# Keep Hilt Modules
-keep @dagger.Module class * { *; }

# Keep Hilt InstallIn
-keep @dagger.hilt.InstallIn class * { *; }

# Keep Hilt Provides
-keep @dagger.Provides class * { *; }

# Keep Hilt Binds
-keep @dagger.Binds class * { *; }

# Keep Hilt Qualifiers
-keep @dagger.Qualifier interface * { *; }

# Keep Hilt Scopes
-keep @dagger.Scope interface * { *; }

# Keep Hilt EntryPoint
-keep @dagger.hilt.EntryPoint interface * { *; }

# Keep Hilt AndroidEntryPoint
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }

# Keep Hilt ViewModel
-keep @dagger.hilt.lifecycle.ViewModel class * { *; }

# Keep Hilt WorkManager
-keep @dagger.hilt.work.WorkerInjector class * { *; }

# Keep Coroutines
-keepclassmembers class * {
    @kotlinx.coroutines.* *;
}

# Keep Serialization
-keepclassmembers class * {
    @kotlinx.serialization.* *;
}

# Keep Room
-keepclassmembers class * {
    @androidx.room.* *;
}

# Keep Hilt
-keepclassmembers class * {
    @dagger.hilt.* *;
}

# Keep Compose
-keepclassmembers class * {
    @androidx.compose.* *;
}

# Keep Lifecycle
-keepclassmembers class * {
    @androidx.lifecycle.* *;
}

# Keep WorkManager
-keepclassmembers class * {
    @androidx.work.* *;
}

# Keep DataStore
-keepclassmembers class * {
    @androidx.datastore.* *;
}

# Keep Navigation
-keepclassmembers class * {
    @androidx.navigation.* *;
}