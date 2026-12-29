# PukurBondhu Release R8 / ProGuard Rules

# Preserve stack trace line numbers safely
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep class * extends androidx.room.migration.Migration { *; }
-dontwarn androidx.room.paging.**

# Moshi & Kotlin reflection/codegen
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

# OkHttp & Retrofit
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**

# CameraX
-keep class androidx.camera.core.** { *; }
-keep class androidx.camera.camera2.** { *; }
-keep class androidx.camera.lifecycle.** { *; }
-keep class androidx.camera.view.** { *; }
-keep interface androidx.camera.core.** { *; }

# Coil image loading
-keep class coil.** { *; }
-dontwarn coil.**

# Firebase AI Logic & App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn com.google.firebase.**

# Local Data & Domain models (safe reflection/JSON serialization)
-keep class com.example.data.local.** { *; }
-keep class com.example.data.remote.** { *; }
-keep class com.example.domain.** { *; }

# Play Services Location & Auth
-dontwarn com.google.android.gms.**

# Jetpack Credential Manager & Google Sign-In (required for R8 release builds)
-keep class androidx.credentials.** { *; }
-keep interface androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# Keep Gson annotations if pulled transitively
-dontwarn com.google.gson.**

# Prevent removal of SpeechRecognizer / TextToSpeech callbacks
-keepclassmembers class * implements android.speech.RecognitionListener { *; }
-keepclassmembers class * extends android.speech.tts.UtteranceProgressListener { *; }
