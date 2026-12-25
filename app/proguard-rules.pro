# ProGuard rules for Dinadasuna V1.0
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep kotlinx.serialization serializers
-keep,includedescriptorclasses class lk.dinadasuna.calendar.data.model.**$$serializer { *; }
-keepclassmembers class lk.dinadasuna.calendar.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class lk.dinadasuna.calendar.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities
-keep class lk.dinadasuna.calendar.data.model.CalendarEventEntity { *; }
