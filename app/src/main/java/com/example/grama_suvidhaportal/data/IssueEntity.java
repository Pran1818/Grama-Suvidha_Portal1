package com.example.grama_suvidhaportal.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "issues",
        foreignKeys = @ForeignKey(
                entity = ProjectEntity.class,
                parentColumns = "id",
                childColumns = "projectId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("projectId")}
)
public class IssueEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String projectId;
    public int rating;

    @NonNull
    public String issueText = "";

    public long timestamp;

    @Ignore
    public IssueEntity(String projectId, int rating, @NonNull String issueText, long timestamp) {
        this.projectId = projectId;
        this.rating = rating;
        this.issueText = issueText;
        this.timestamp = timestamp;
    }

    public IssueEntity() {
    }
}
