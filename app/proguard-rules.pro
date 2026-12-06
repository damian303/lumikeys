# R8 rules for the release build. The defaults (proguard-android-optimize.txt) already
# keep JNI native method names, which is all the C++ side (jni_bridge.cpp) relies on:
# it never calls back into Kotlin or looks up classes or fields by name.

# Keep file and line numbers so Play Console crash reports point at the right line
# (they are deobfuscated with the mapping file in the bundle).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
