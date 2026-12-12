package app.hopnhat.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.hopnhat.database.WorkspaceRepository
import app.hopnhat.model.Conversation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
internal class ShellViewModel(repository: WorkspaceRepository) : ViewModel() {
    val conversations: StateFlow<List<Conversation>?> = repository.conversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val query = MutableStateFlow("")
    val results = query.debounce(200).flatMapLatest(repository::search)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
