# Add project specific ProGuard rules here.
# Preserves @Keep models, Firestore documents, Firebase AI, App Check, reCAPTCHA, and Compose targets.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.model.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.firebase.appcheck.interop.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class com.google.android.gms.recaptchabase.** { *; }
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.components.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
