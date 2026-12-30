# Keep Room entities & DAOs
-keep class com.rxguard.setu.Recall { *; }
-keep class com.rxguard.setu.Check { *; }
-keep class com.rxguard.setu.Medicine { *; }
-keep class com.rxguard.setu.ReminderEntity { *; }
-keep class com.rxguard.setu.ReminderEventEntity { *; }
-keep class com.rxguard.setu.RecallAlertEntity { *; }
-keep class com.rxguard.setu.RecallSyncEntity { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep BroadcastReceiver
-keep class com.rxguard.setu.ReminderReceiver { *; }
