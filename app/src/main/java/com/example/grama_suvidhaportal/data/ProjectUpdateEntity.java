package com.example.grama_suvidhaportal.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "project_updates",
        foreignKeys = @ForeignKey(
                entity = ProjectEntity.class,
                parentColumns = "id",
                childColumns = "projectId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("projectId")}
)
public class ProjectUpdateEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String projectId;
    public String timestamp;

    @NonNull
    public String message = "";

    @Ignore
    public ProjectUpdateEntity(String projectId, String timestamp, @NonNull String message) {
        this.projectId = projectId;
        this.timestamp = timestamp;
        this.message = message;
    }

    public ProjectUpdateEntity() {
    }
}
