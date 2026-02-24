# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /usr/local/lib/android/sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Gson
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keep class com.ujereading.app.data.model.** { *; }
-keep class com.ujereading.app.data.local.** { *; }
-keep class com.ujereading.app.data.network.** { *; }
-dontwarn com.google.gson.annotations.**

# Room
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.android.AndroidExceptionPreHandler {
    <init>();
}

# Hilt
-keep class com.ujereading.app.UjeApplication_HiltComponents { *; }
-keep class dagger.hilt.internal.aggregatedroot.codegen.** { *; }
-keep class dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper$1
-keep class dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper$1 { *; }

# OkHttp
-keepattributes *Annotation*
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# R8/ProGuard rules for debugging
-keepattributes SourceFile,LineNumberTable


# SLF4J (likely from Pusher or other libs)
-dontwarn org.slf4j.**
-keep class org.slf4j.** { *; }
-dontwarn java.lang.invoke.MethodHandle
-dontwarn java.lang.invoke.MethodType
