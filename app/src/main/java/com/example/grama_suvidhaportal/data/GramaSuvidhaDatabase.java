package com.example.grama_suvidhaportal.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {ProjectEntity.class, ProjectUpdateEntity.class, IssueEntity.class},
        version = 2,
        exportSchema = false
)
public abstract class GramaSuvidhaDatabase extends RoomDatabase {

    public abstract ProjectDao projectDao();

    private static volatile GramaSuvidhaDatabase INSTANCE;

    public static GramaSuvidhaDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (GramaSuvidhaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    GramaSuvidhaDatabase.class,
                                    "grama_suvidha.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

