# Keep Moshi generated adapters and annotated model classes
-keepclasseswithmembers class com.example.** {
    @com.squareup.moshi.JsonClass *;
}
-keep class * extends com.squareup.moshi.JsonAdapter { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# Keep Room database & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }

# Keep app data models and generated BuildConfig fields
-keep class com.example.model.** { *; }
-keep class com.example.data.local.** { *; }
-keepclassmembers class com.example.BuildConfig { *; }

# Retrofit / OkHttp safe rules
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Keep WebView/Android speech callbacks safe
-keepclassmembers class * extends android.speech.tts.UtteranceProgressListener { *; }
