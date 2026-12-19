# R8 optimization and keep rules for GPS Map Camera

# Strip verbose/debug logging in release builds for smaller DEX and faster runtime
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Keep ExifInterface & CameraX reflective constructors intact
-keepclassmembers class androidx.camera.** { *; }
-dontwarn com.google.errorprone.annotations.**
