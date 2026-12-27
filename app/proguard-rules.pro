# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.meditally.**$$serializer { *; }
-keepclassmembers class com.northfield.meditally.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.meditally.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepattributes Exceptions
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-keep class com.google.firebase.ai.** { *; }
-keep enum com.northfield.meditally.** { *; }

# ML Kit On-Device Text Recognition
-dontwarn com.google.mlkit.**
-keep class com.google.mlkit.vision.text.** { *; }

# Glance Widgets
-keep class com.northfield.meditally.widget.** { *; }
