# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# -warning-mode all

# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in D:\datashare\Android\sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

-dontwarn org.apache.http.**
-dontwarn android.net.http.AndroidHttpClient

#-dontwarn com.google.android.gms.**

#-keep public class android.net.http.SslError
#-keep public class android.webkit.WebViewClient

#-dontwarn android.webkit.WebView
#-dontwarn android.net.http.SslError
#-dontwarn android.webkit.WebViewClient

-keep class com.rongoapp** { *; }
-keepattributes *Annotation*, Exceptions, Signature, Deprecated, SourceFile, SourceDir, LineNumberTable, LocalVariableTable, LocalVariableTypeTable, Synthetic, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeInvisibleAnnotations, RuntimeVisibleParameterAnnotations, RuntimeInvisibleParameterAnnotations, AnnotationDefault, InnerClasses
##
##
####---------------Begin: proguard configuration for Gson  ----------
### Gson uses generic type information stored in a class file when working with fields. Proguard
### removes such information by default, so configure it to keep all of it.

-dontwarn sun.misc.**

-keepclassmembers class rx.internal.util.unsafe.*ArrayQueue*Field* {
   long producerIndex;
   long consumerIndex;
}
-dontnote rx.internal.util.PlatformDependent

#-printconfiguration ~/tmp/full-r8-config.txt

-keepattributes LineNumberTable,SourceFile
-renamesourcefileattribute SourceFile

##
### Prevent proguard from stripping interface information from TypeAdapterFactory,
### JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
#-keep class * implements com.google.gson.TypeAdapterFactory
#-keep class * implements com.google.gson.JsonSerializer
#-keep class * implements com.google.gson.JsonDeserializer
##
####---------------End: proguard configuration for Gson  ----------
##
##
##
##
####---------------Begin: proguard configuration  ----------
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference

-keepclasseswithmembernames class * {
    native <methods>;
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keepclassmembers class * extends android.app.Activity {
   public void *(android.view.View);
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

##
####---------------End: proguard configuration ----------
##
##
####---------------Begin: proguard configuration  ----------
##### OKHTTP
##
### Platform calls Class.forName on types which do not exist on Android to determine platform.
-dontnote okhttp3.internal.Platform
##
##
##### OKIO
##
### java.nio.file.* usage which cannot be used at runtime. Animal sniffer annotation.
-dontwarn okio.Okio
### JDK 7-only method which is @hide on Android. Animal sniffer annotation.
-dontwarn okio.DeflaterSink
##
####---------------Begin: proguard configuration for Android Support  ----------
#-dontwarn android.support.**
##
####---------------End    : proguard configuration for Android Support  ----------
##
####---------------Begin: proguard configuration for FireBase  ----------
-dontwarn org.apache.**
-dontwarn org.w3c.dom.**

#-keep class com.uxcam.** { *; }
-dontwarn com.uxcam.**

# This is generated automatically by the Android Gradle plugin.
-dontwarn org.conscrypt.Conscrypt$Version
-dontwarn org.conscrypt.Conscrypt
-dontwarn org.conscrypt.ConscryptHostnameVerifier
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE

# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keep public class * implements java.lang.reflect.Type

-ignorewarnings

-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

-keep class com.rongoapp.** { *; }  # Prevent ProGuard from obfuscating essential classes.
-keep class * extends android.app.Activity  # Keep activity classes to avoid runtime crashes.
-dontwarn javax.annotation.**  # Ignore warnings about missing classes.


# Keep the class with a specific name
-keep class com.rongoapp.activities.LaunchActivity { *; }
-keep class com.rongoapp.activities.LoginActivity { *; }
-keep class com.rongoapp.activities.RegisterActivity { *; }
-keep class com.rongoapp.activities.OTPActivity { *; }
-keep class com.rongoapp.activities.LocationActivity { *; }
-keep class com.rongoapp.activities.HomeActivity { *; }
-keep class com.rongoapp.activities.ProfileActivity { *; }
-keep class com.rongoapp.activities.PostQuestionActivity { *; }
-keep class com.rongoapp.activities.PostDetailsActivity { *; }

# Keep all methods in a class used by reflection
-keepclassmembers class * {
    public <methods>;
}



###---------------End: proguard configuration ----------