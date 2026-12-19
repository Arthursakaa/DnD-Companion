# Keep Kotlinx Serialization models used with Supabase Postgrest & SRD 5.2.1 JSON
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.rolleum.core.model.**$$serializer { *; }
-keepclassmembers class com.rolleum.core.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.rolleum.core.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
