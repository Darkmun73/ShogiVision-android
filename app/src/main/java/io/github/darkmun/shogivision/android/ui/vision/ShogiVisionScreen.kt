package io.github.darkmun.shogivision.android.ui.vision

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import io.github.darkmun.shogivision.android.ui.vision.component.BoardCanvas

@Composable
fun ShogiVisionScreen(
    viewModel: ShogiVisionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShogiVisionScreen(
        uiState = uiState,
        onSelectImage = viewModel::onSelectImage
    )
}

@Composable
private fun ShogiVisionScreen(
    uiState: ShogiVisionUiState,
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
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(verticalPadding),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = verticalPadding)
                    .align(alignment = Alignment.TopCenter)
            ) {
                uiState.board?.let {
                    BoardCanvas(
                        board = it,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                    )
                }
                AsyncImage(
                    model = uiState.selectedImage,
                    contentDescription = "Selected board image",
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .aspectRatio(ShogiBoardDefaults.BoardAspectRatio)
                        .border(1.dp, Color.Black)
                )
            }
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
fun ShogiVisionScreenPreview() {
    ShogiVisionAndroidTheme {
        ShogiVisionScreen(
            uiState = ShogiVisionUiState(
                board = BoardExample
            ),
            onSelectImage = {}
        )
    }
}