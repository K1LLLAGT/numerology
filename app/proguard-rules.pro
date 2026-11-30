# ── Engine ────────────────────────────────────────────────────────────────────
# Keep all engine classes; they are referenced by name via reflection in Room
# and potentially by deserialization in future export features.
-keep class net.k1lllagt.numerology.engine.** { *; }

# ── Room ──────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    abstract *;
}

# ── Koin ──────────────────────────────────────────────────────────────────────
-keep class org.koin.** { *; }
-keepnames class * { @org.koin.core.annotation.* *; }

# ── Kotlin coroutines ─────────────────────────────────────────────────────────
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# ── DataStore ─────────────────────────────────────────────────────────────────
-keep class androidx.datastore.** { *; }

# ── Glance widget ─────────────────────────────────────────────────────────────
-keep class androidx.glance.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }

# ── WorkManager ───────────────────────────────────────────────────────────────
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ── Compose ───────────────────────────────────────────────────────────────────
# Compose relies on reflection for preview; keep preview annotations in debug.
-keepattributes RuntimeVisibleAnnotations

# ── JSON (org.json — built into Android; no keep rules needed) ────────────────

# ── Suppress verbose notes ────────────────────────────────────────────────────
-dontnote kotlinx.serialization.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
