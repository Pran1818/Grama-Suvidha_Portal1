package com.example.grama_suvidhaportal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.grama_suvidhaportal.data.GramaSuvidhaDatabase
import com.example.grama_suvidhaportal.data.MockProjectRemoteDataSource
import com.example.grama_suvidhaportal.data.ProjectEntity
import com.example.grama_suvidhaportal.data.ProjectRepository
import com.example.grama_suvidhaportal.data.ProjectUpdateEntity
import com.example.grama_suvidhaportal.preferences.LanguagePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProjectListItemUi(
    val id: String,
    val titleBilingual: String,
    val category: String,
    val budget: Long,
    val deadline: String,
    val thumbnailImage: String?,
    val statusTag: String,
    val progressPercent: Int,
    val statusText: String
)

data class ProjectDetailUi(
    val project: ProjectEntity,
    val updates: List<ProjectUpdateEntity>,
    val language: String
)

class ProjectListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val db = GramaSuvidhaDatabase.getInstance(application)
    private val repo = ProjectRepository(
        dao = db.projectDao(),
        remote = MockProjectRemoteDataSource(application)
    )
    private val langPrefs = LanguagePreferences(application)

    val uiState: StateFlow<List<ProjectListItemUi>> =
        repo.projects
            .combine(langPrefs.languageFlow) { projects, lang ->
                projects.map {
                    val titleBilingual = "${it.nameEn} / ${it.nameKn}"
                    ProjectListItemUi(
                        id = it.id,
                        titleBilingual = titleBilingual,
                        category = it.category,
                        budget = it.budget,
                        deadline = it.expectedCompletionDate,
                        thumbnailImage = it.thumbnailImage,
                        statusTag = it.statusTag,
                        progressPercent = it.progressPercent,
                        statusText = it.statusText
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val language: StateFlow<String> =
        langPrefs.languageFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = LanguagePreferences.LANG_EN
            )

    init {
        viewModelScope.launch {
            repo.refreshFromMock()
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            langPrefs.setLanguage(lang)
        }
    }
}

class ProjectDetailViewModel(
    application: Application,
    private val projectId: String
) : AndroidViewModel(application) {

    private val db = GramaSuvidhaDatabase.getInstance(application)
    private val repo = ProjectRepository(
        dao = db.projectDao(),
        remote = MockProjectRemoteDataSource(application)
    )
    private val langPrefs = LanguagePreferences(application)

    val uiState: StateFlow<ProjectDetailUi?> =
        combine(
            repo.project(projectId),
            repo.updates(projectId),
            langPrefs.languageFlow
        ) { project, updates, lang ->
            project?.let {
                ProjectDetailUi(
                    project = it,
                    updates = updates,
                    language = lang
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun submitIssue(rating: Int, issueText: String) {
        viewModelScope.launch {
            repo.submitIssue(
                projectId = projectId,
                rating = rating,
                issueText = issueText,
                timestamp = System.currentTimeMillis()
            )
        }
    }
}

class ProjectDetailViewModelFactory(
    private val application: Application,
    private val projectId: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectDetailViewModel(application, projectId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

