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

# WorkManager instantiates InputMergers by reflection. Its own consumer rule
# (2.9.1) keeps the classes but not their constructors, and R8 full mode drops the
# no-arg constructor, so every OneTimeWorkRequest (the model download) fails with
# "Could not create Input Merger androidx.work.OverwritingInputMerger".
-keep class * extends androidx.work.InputMerger { public <init>(); }

# ML Kit registers its components through Firebase's ComponentDiscovery, which
# instantiates each ComponentRegistrar by reflection. Without this, R8 strips their
# constructors and ML Kit Text Recognition (LabelTiler) fails to initialise.
-keep class * implements com.google.firebase.components.ComponentRegistrar { public <init>(); }
