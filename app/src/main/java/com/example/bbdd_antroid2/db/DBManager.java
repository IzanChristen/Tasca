package com.example.bbdd_antroid2.db;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Tasca.class, Tag.class, TascaTag.class}, version = 1, exportSchema = false)
public abstract class DBManager extends RoomDatabase {

    private static final String TAG = "DBManager";
    private static DBManager dbInstance;

    public abstract TascaDao tascaDao();
    public abstract TagDao tagDao();
    public abstract TascaTagDao tascaTagDao();

    public static synchronized DBManager getDbInstance(Context context) {
        if (dbInstance == null) {
            dbInstance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            DBManager.class,
                            "tasques_database"
                    )
                    .addCallback(roomCallback)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return dbInstance;
    }

    private static RoomDatabase.Callback roomCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Log.d(TAG, "Base de datos creada - insertando tags iniciales");

            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    if (dbInstance != null) {
                        TagDao tagDao = dbInstance.tagDao();

                        Tag casaTag = tagDao.getTagByNom("casa");
                        if (casaTag == null) {
                            tagDao.insertTag(new Tag("casa"));
                            Log.d(TAG, "Tag 'casa' insertado");
                        }

                        Tag feinaTag = tagDao.getTagByNom("feina");
                        if (feinaTag == null) {
                            tagDao.insertTag(new Tag("feina"));
                            Log.d(TAG, "Tag 'feina' insertado");
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error insertando tags iniciales", e);
                }
            });
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            Log.d(TAG, "Base de datos abierta");
        }
    };
}