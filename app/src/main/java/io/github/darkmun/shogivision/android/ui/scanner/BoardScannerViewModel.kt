package io.github.darkmun.shogivision.android.ui.scanner

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BoardScannerViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(BoardScannerUiState())
    val uiState: StateFlow<BoardScannerUiState> = _uiState.asStateFlow()

    fun onSelectImage(image: Uri) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedImage = image
            )
        }
    }
}