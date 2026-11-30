# ProGuard / R8 rules for XCJ2 :app
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

# Keep all serialized game models and kotlinx.serialization companions/serializers
-keep class com.xcj2.model.** { *; }
-keep class com.xcj2.data.**$Companion { *; }
-keep class com.xcj2.app.data.** { *; }
-keepclassmembers class **$$serializer {
    public static final ** INSTANCE;
}
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & generated Impl classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep custom SurfaceView and Android lifecycle callbacks
-keep public class com.xcj2.engine2d.WorldSurfaceView { *; }
