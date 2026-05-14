package com.example.grama_suvidhaportal.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import kotlinx.coroutines.flow.Flow;

@Dao
public interface ProjectDao {

    @Query("SELECT * FROM projects ORDER BY expectedCompletionDate")
    Flow<List<ProjectEntity>> getProjectsFlow();

    @Query("SELECT * FROM projects WHERE id = :projectId")
    Flow<List<ProjectEntity>> getProjectsByIdFlow(String projectId);

    @Query("SELECT * FROM project_updates WHERE projectId = :projectId ORDER BY timestamp")
    Flow<List<ProjectUpdateEntity>> getUpdatesForProject(String projectId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertProjects(List<ProjectEntity> projects);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertUpdates(List<ProjectUpdateEntity> updates);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertIssue(IssueEntity issue);

    @Query("DELETE FROM projects")
    void clearAllProjects();

    @Query("DELETE FROM project_updates")
    void clearAllUpdates();
}

