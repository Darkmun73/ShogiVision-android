package io.github.darkmun.shogivision.android.ui.scanner

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.darkmun.shogivision.android.R
import io.github.darkmun.shogivision.android.ui.theme.ShogiVisionAndroidTheme

@Composable
fun BoardScannerScreen(
    viewModel: BoardScannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BoardScannerScreen(
        uiState = uiState,
        onSelectImage = viewModel::onSelectImage
    )
}

@Composable
private fun BoardScannerScreen(
    uiState: BoardScannerUiState,
    onSelectImage: (Uri) -> Unit
) {
    Scaffold() { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val pickMedia =
                rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
                    uri?.let { onSelectImage(it) }
                }
            val verticalPadding = 10.dp
            AsyncImage(
                model = uiState.selectedImage,
                contentDescription = "Selected board image",
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .aspectRatio(ShogiBoardRatio)
                    .padding(top = verticalPadding)
                    .border(1.dp, Color.Black)
                    .align(Alignment.TopCenter)
            )
            Button(
                onClick = {
                    pickMedia.launch(
                        PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = verticalPadding)
            ) {
                Text(
                    text = stringResource(R.string.select_image_button),
                )
            }
        }
    }
}

@Preview(
    name = "Light Mode",
    showSystemUi = true,
    showBackground = true
)
@Preview(
    name = "Dark Mode",
    showSystemUi = true,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun BoardScannerScreenPreview() {
    ShogiVisionAndroidTheme {
        BoardScannerScreen(
            uiState = BoardScannerUiState(),
            onSelectImage = {}
        )
    }
}

private const val ShogiBoardRatio = 11f/12f