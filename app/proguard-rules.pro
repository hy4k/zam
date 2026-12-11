# Holy Moly ! — Production R8 / ProGuard Rules for Google Play Release Builds
# Keeps JNI, reflection, serialization, WebRTC, Supabase, Ktor, Room, and Firebase AI Logic intact
# when `isMinifyEnabled = true` is enabled for release builds.

-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# 1. Stream WebRTC Android (native JNI bindings & callbacks)
-keep class org.webrtc.** { *; }
-dontwarn org.webrtc.**

# 2. Kotlinx Serialization (Navigation Compose @Serializable routes, DTOs, DataChannel packets)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# 3. Supabase Kotlin SDK & Ktor OkHttp Engine
-keep class io.github.jan.supabase.** { *; }
-dontwarn io.github.jan.supabase.**
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**

# 4. Firebase AI Logic & App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn com.google.firebase.ai.**

# 5. Room Database & Local Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# 6. Socket.IO / JSON
-keep class io.socket.** { *; }
-dontwarn io.socket.**
