# Keep Room Entities and DAOs
-keep class com.example.apprecordatorios.data.local.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <init>();
}

# Keep Domain Models & Data Classes
-keep class com.example.apprecordatorios.Recordatorio { *; }
-keep class com.example.apprecordatorios.Prioridad { *; }
-keep class com.example.apprecordatorios.data.remote.** { *; }

# Moshi & Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}

# Kotlin Serialization
-keepattributes *Annotation*, ElementValuePairs
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# Firebase Firestore
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.auth.** { *; }