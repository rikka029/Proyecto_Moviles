package com.example.proyecto_moviles.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyecto_moviles.data.MediaEntry
import com.example.proyecto_moviles.data.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class MediaViewModel(private val repository: MediaRepository) : ViewModel() {
    val media = repository.media.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun guardar(entry: MediaEntry, done: () -> Unit) {
        viewModelScope.launch { repository.guardar(entry); done() }
    }
    fun eliminar(entry: MediaEntry, done: () -> Unit) {
        viewModelScope.launch { repository.eliminar(entry); done() }
    }
}
class MediaViewModelFactory(private val repository: MediaRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MediaViewModel::class.java))
        return MediaViewModel(repository) as T
    }
}
