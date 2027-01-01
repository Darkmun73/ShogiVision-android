package io.github.darkmun.shogivision.android.ui.vision

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.darkmun.shogivision.android.domain.ImageLoader
import io.github.darkmun.shogivision.android.domain.flatMap
import io.github.darkmun.shogivision.android.domain.model.ImageSource
import io.github.darkmun.shogivision.android.domain.onSuccess
import io.github.darkmun.shogivision.android.domain.usecase.DigitizeBoardFromImageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShogiVisionViewModel @Inject constructor(
    private val imageLoader: ImageLoader,
    private val digitizeBoardFromImage: DigitizeBoardFromImageUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow(ShogiVisionUiState())
    val uiState: StateFlow<ShogiVisionUiState> = _uiState.asStateFlow()

    fun onSelectImage(imageUri: Uri) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedImage = imageUri
            )
        }
        viewModelScope.launch {
            val imageSource = ImageSource(imageUri.toString())
            imageLoader.load(imageSource).flatMap { image ->
                digitizeBoardFromImage(image)
            }.onSuccess { board ->
                _uiState.update { currentState ->
                    currentState.copy(
                        board = board
                    )
                }
            } // TODO: onFailure
        }
    }
}