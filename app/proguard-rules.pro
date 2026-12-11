# Add project specific ProGuard rules here.
# Preserves @Keep models, Firestore documents, Firebase AI, and Compose reflection targets while enabling R8 delta shrinking.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.model.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
