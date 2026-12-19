# Shelfly R8 rules. Library rules (Room, Hilt, WorkManager, OkHttp, ML Kit, Compose)
# come from their own consumer rules; only what those don't cover is listed here.

# Keep file/line info so Play Console crash reports can be deobfuscated with the
# mapping file that CI uploads.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# LiteRT-LM runs the on-device model through JNI. Native code looks up Java classes,
# methods and fields by name, so renaming or removing them breaks inference at runtime.
-keep class com.google.ai.edge.litertlm.** { *; }
-keepclasseswithmembernames class * { native <methods>; }

# AppFunctions: the system binds the generated service and the function metadata in
# assets refers to functions and DTOs by name. Keep Shelfly's AppFunctions surface
# intact so external agents (Gemini) keep working.
-keep class dev.ishubhamsingh.shelfly.appfunctions.** { *; }
