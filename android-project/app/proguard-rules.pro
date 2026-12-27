# Keep Compose, DataStore, and Launcher models intact under R8
-keepattributes *Annotation*
-keepattributes Signature
-keep class com.karal.terminalos.model.** { *; }
-dontwarn androidx.datastore.**
