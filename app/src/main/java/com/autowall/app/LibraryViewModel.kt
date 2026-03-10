package com.autowall.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.autowall.app.data.CloudinaryRepository
import com.autowall.app.data.CloudinaryWallpaper
import com.autowall.app.data.WallpaperCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = CloudinaryRepository()
    
    private val _wallpapers = MutableStateFlow<List<CloudinaryWallpaper>>(emptyList())
    val wallpapers: StateFlow<List<CloudinaryWallpaper>> = _wallpapers.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow<WallpaperCategory?>(WallpaperCategory.NATURE)
    val selectedCategory: StateFlow<WallpaperCategory?> = _selectedCategory.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    init {
        loadWallpapers(WallpaperCategory.NATURE)
    }
    
    fun selectCategory(category: WallpaperCategory?) {
        _selectedCategory.value = category
        _searchQuery.value = ""
        loadWallpapers(category)
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isEmpty()) {
            loadWallpapers(_selectedCategory.value)
        } else {
            searchWallpapers(query)
        }
    }
    
    fun clearSearch() {
        _searchQuery.value = ""
        loadWallpapers(_selectedCategory.value)
    }
    
    private fun loadWallpapers(category: WallpaperCategory?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.getWallpapersByCategory(category)
                .onSuccess { wallpapers ->
                    _wallpapers.value = wallpapers
                }
                .onFailure { exception ->
                    _error.value = exception.message ?: "Failed to load wallpapers"
                }
            
            _isLoading.value = false
        }
    }
    
    private fun searchWallpapers(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            repository.searchWallpapers(query)
                .onSuccess { wallpapers ->
                    _wallpapers.value = wallpapers
                }
                .onFailure { exception ->
                    _error.value = exception.message ?: "Search failed"
                }
            
            _isLoading.value = false
        }
    }
    
    fun refresh() {
        if (_searchQuery.value.isEmpty()) {
            loadWallpapers(_selectedCategory.value)
        } else {
            searchWallpapers(_searchQuery.value)
        }
    }
}
