# Keep Kotlin serialization routes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class info.firozansari.cleanarchitecture.**$$serializer { *; }
-keepclassmembers class info.firozansari.cleanarchitecture.** {
    *** Companion;
}
-keepclasseswithmembers class info.firozansari.cleanarchitecture.** {
    kotlinx.serialization.KSerializer serializer(...);
}
