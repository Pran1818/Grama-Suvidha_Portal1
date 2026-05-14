package com.example.grama_suvidhaportal.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class MockProjectRemoteDataSource(
    private val context: Context
) {

    suspend fun loadProjectsFromAssets(): List<ProjectWithUpdatesRaw> = withContext(Dispatchers.IO) {
        val inputStream = context.assets.open("mock_projects.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(jsonString)
        val projectsJson = root.getJSONArray("projects")
        val result = mutableListOf<ProjectWithUpdatesRaw>()
        for (i in 0 until projectsJson.length()) {
            val p = projectsJson.getJSONObject(i)
            val id = p.getString("id")
            val name = p.getJSONObject("name")
            val nameEn = name.getString("en")
            val nameKn = name.getString("kn")
            val category = p.optString("category", "All")
            val budget = p.getLong("budget")
            val allocated = p.optLong("allocated", 0)
            val contractor = p.optString("contractor", "")
            val expectedCompletionDate = p.getString("expectedCompletionDate")
            val progressPercent = p.getInt("progressPercent")
            val statusText = p.getString("statusText")
            val statusTag = p.optString("statusTag", "In Progress")
            val isCompleted = p.optBoolean("isCompleted", false)
            val lastUpdatedEpochMs = p.optLong("lastUpdatedEpochMs", 0)
            val images = p.getJSONObject("images")
            val thumbnailImage = images.optString("thumbnail", null)
            val beforeImage = images.optString("before", null)
            val afterImage = images.optString("after", null)

            val updatesJson = p.getJSONArray("updates")
            val updates = mutableListOf<ProjectUpdateRaw>()
            for (j in 0 until updatesJson.length()) {
                val u = updatesJson.getJSONObject(j)
                updates += ProjectUpdateRaw(
                    projectId = id,
                    timestamp = u.getString("timestamp"),
                    message = u.getString("message")
                )
            }

            result += ProjectWithUpdatesRaw(
                project = ProjectEntity(
                    id,
                    nameEn,
                    nameKn,
                    category,
                    budget,
                    allocated,
                    contractor,
                    expectedCompletionDate,
                    progressPercent,
                    statusText,
                    statusTag,
                    isCompleted,
                    lastUpdatedEpochMs,
                    thumbnailImage,
                    beforeImage,
                    afterImage
                ),
                updates = updates
            )
        }
        result
    }
}

data class ProjectWithUpdatesRaw(
    val project: ProjectEntity,
    val updates: List<ProjectUpdateRaw>
)

data class ProjectUpdateRaw(
    val projectId: String,
    val timestamp: String,
    val message: String
)

