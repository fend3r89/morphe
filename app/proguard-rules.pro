# Keep MorpheBridge AppFunctions service and serializable models intact under R8
-keep class com.morphebridge.app.appfunctions.** { *; }
-keep @androidx.appfunctions.AppFunctionServiceEntryPoint class * { *; }
-keepclassmembers class * {
    @androidx.appfunctions.AppFunctionDeclaration <methods>;
}
-keep @androidx.appfunctions.AppFunctionSerializable class * { *; }
