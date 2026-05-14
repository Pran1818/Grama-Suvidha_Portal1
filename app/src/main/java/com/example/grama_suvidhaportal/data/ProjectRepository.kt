package com.example.grama_suvidhaportal.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProjectRepository(
    private val dao: ProjectDao,
    private val remote: MockProjectRemoteDataSource
) {

    val projects: Flow<List<ProjectEntity>> = dao.getProjectsFlow()

    fun project(projectId: String): Flow<ProjectEntity?> =
        dao.getProjectsByIdFlow(projectId).map { list -> list.firstOrNull() }

    fun updates(projectId: String): Flow<List<ProjectUpdateEntity>> =
        dao.getUpdatesForProject(projectId)

    suspend fun refreshFromMock() {
        withContext(Dispatchers.IO) {
            val fromMock = remote.loadProjectsFromAssets()
            dao.clearAllProjects()
            dao.clearAllUpdates()
            val projectEntities = fromMock.map { it.project }
            val updateEntities = fromMock.flatMap { raw ->
                raw.updates.map {
                    ProjectUpdateEntity(
                        it.projectId,
                        it.timestamp,
                        it.message
                    )
                }
            }
            dao.upsertProjects(projectEntities)
            dao.upsertUpdates(updateEntities)
        }
    }

    suspend fun submitIssue(projectId: String, rating: Int, issueText: String, timestamp: Long) {
        withContext(Dispatchers.IO) {
            dao.insertIssue(
                IssueEntity(
                    projectId,
                    rating,
                    issueText,
                    timestamp
                )
            )
        }
    }
}

