# CruxLedger R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt
-keep @kotlinx.serialization.Serializable class com.northfield.cruxledger.** { *; }
-keepclassmembers enum com.northfield.cruxledger.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.cruxledger.**$$serializer { *; }
-keepclassmembers class com.northfield.cruxledger.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.cruxledger.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class com.northfield.cruxledger.data.local.** { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepclassmembers class com.northfield.cruxledger.data.remote.** { *; }

# Jetpack Glance Widgets
-keep class com.northfield.cruxledger.widget.** { *; }
