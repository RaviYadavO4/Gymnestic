package com.dev.gymnestic.ui.screens.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.ArticleItem
import com.dev.gymnestic.domain.usecase.GetArticlesUseCase
import com.dev.gymnestic.domain.usecase.ToggleArticleLikeUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ArticleUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val articles: List<ArticleItem> = emptyList(),
    val selectedArticle: ArticleItem? = null
)

class ArticleViewModel(
    getArticlesUseCase: GetArticlesUseCase,
    private val toggleArticleLikeUseCase: ToggleArticleLikeUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSearching = MutableStateFlow(false)
    private val _selectedId = MutableStateFlow("1")

    val uiState: StateFlow<ArticleUiState> = combine(
        _searchQuery,
        _isSearching,
        _selectedId,
        getArticlesUseCase()
    ) { query, searching, selectedId, list ->
        val current = list.find { it.id == selectedId } ?: list.firstOrNull()
        ArticleUiState(
            searchQuery = query,
            isSearching = searching,
            articles = list,
            selectedArticle = current?.copy(title = current.title.replace("\n", " "))
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArticleUiState()
    )

    fun toggleSearch() {
        _isSearching.update { !it }
        _searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectArticle(articleId: String) {
        _selectedId.value = articleId
    }

    fun toggleLike() {
        viewModelScope.launch {
            toggleArticleLikeUseCase(_selectedId.value)
        }
    }
}

