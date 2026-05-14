package com.example.grama_suvidhaportal.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "projects")
public class ProjectEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    public String nameEn;
    public String nameKn;
    public String category;
    public long budget;
    public long allocated;
    public String contractor;
    public String expectedCompletionDate;
    public int progressPercent;
    public String statusText;
    public String statusTag;
    public boolean isCompleted;
    public long lastUpdatedEpochMs;
    public String thumbnailImage;
    public String beforeImage;
    public String afterImage;

    @Ignore
    public ProjectEntity(
            @NonNull String id,
            String nameEn,
            String nameKn,
            String category,
            long budget,
            long allocated,
            String contractor,
            String expectedCompletionDate,
            int progressPercent,
            String statusText,
            String statusTag,
            boolean isCompleted,
            long lastUpdatedEpochMs,
            String thumbnailImage,
            String beforeImage,
            String afterImage
    ) {
        this.id = id;
        this.nameEn = nameEn;
        this.nameKn = nameKn;
        this.category = category;
        this.budget = budget;
        this.allocated = allocated;
        this.contractor = contractor;
        this.expectedCompletionDate = expectedCompletionDate;
        this.progressPercent = progressPercent;
        this.statusText = statusText;
        this.statusTag = statusTag;
        this.isCompleted = isCompleted;
        this.lastUpdatedEpochMs = lastUpdatedEpochMs;
        this.thumbnailImage = thumbnailImage;
        this.beforeImage = beforeImage;
        this.afterImage = afterImage;
    }

    public ProjectEntity() {
    }
}
