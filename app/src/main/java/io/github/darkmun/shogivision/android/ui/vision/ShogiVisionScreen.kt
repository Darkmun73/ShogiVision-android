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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.github.darkmun.shogivision.android.R
import io.github.darkmun.shogivision.android.domain.model.Board
import io.github.darkmun.shogivision.android.ui.theme.ShogiVisionAndroidTheme
import io.github.darkmun.shogivision.android.ui.vision.component.BoardCanvas
import kotlinx.coroutines.launch

private enum class ScanPipelineTab(val stringId: Int) {
    SCAN(R.string.scan_tab),
    SCANNED_BOARD(R.string.scanned_board_tab)
}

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
        val tabs = listOf(
            stringResource(R.string.scan_tab),
            stringResource(R.string.scanned_board_tab)
        )
        val pagerState = rememberPagerState(pageCount = tabs::size, initialPage = 0)
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = pagerState.currentPage
            ) {
                ScanPipelineTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = {
                            Text(
                                text = stringResource(tab.stringId)
                            )
                        }
                    )
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp, horizontal = 25.dp)
            ) { page ->
                when (ScanPipelineTab.entries[page]) {
                    ScanPipelineTab.SCAN -> ScanPage(
                        selectedImage = uiState.selectedImage,
                        onSelectImage = onSelectImage
                    )
                    ScanPipelineTab.SCANNED_BOARD -> ScannedBoardPage(
                        board = uiState.board
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanPage(
    selectedImage: Uri?,
    onSelectImage: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
    ) {
        if (selectedImage != null) {
            AsyncImage(
                model = selectedImage,
                contentDescription = "Selected board image",
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight(Alignment.Top)
                    .fillMaxWidth(0.9f)
                    .aspectRatio(ShogiBoardDefaults.BoardAspectRatio)
                    .border(1.dp, Color.Black)
            )
        } else {
            PagePlaceholder(
                title = stringResource(R.string.scan_page_placeholder_title),
                subtitle = stringResource(R.string.scan_page_placeholder_subtitle),
                modifier = Modifier
                    .weight(1f)
            )
        }

        val pickMedia =
            rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
                uri?.let { onSelectImage(it) }
            }
        Button(
            onClick = {
                pickMedia.launch(
                    PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                )
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.select_image_button),
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScannedBoardPage(
    board: Board?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        if (board != null) {
            BoardCanvas(
                board = board,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .align(alignment = Alignment.TopCenter)
            )
        } else {
            PagePlaceholder(
                title = stringResource(R.string.scanned_board_placeholder_title),
                subtitle = stringResource(R.string.scanned_board_placeholder_subtitle),
                modifier = Modifier
                    .align(alignment = Alignment.Center)
            )
        }
    }
}

@Composable
private fun PagePlaceholder(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Text(
            text = title,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(
    name = "No scanned - Light Mode",
    showSystemUi = true,
    showBackground = true
)
@Preview(
    name = "No scanned - Dark Mode",
    showSystemUi = true,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun ShogiVisionScreenNoScannedPreview() {
    ShogiVisionAndroidTheme {
        ShogiVisionScreen(
            uiState = ShogiVisionUiState(),
            onSelectImage = {}
        )
    }
}

@Preview(
    name = "Scanned - Light Mode",
    showSystemUi = true,
    showBackground = true
)
@Preview(
    name = "Scanned - Dark Mode",
    showSystemUi = true,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun ShogiVisionScreenScannedPreview() {
    ShogiVisionAndroidTheme {
        ShogiVisionScreen(
            uiState = ShogiVisionUiState(
                board = BoardExample,
                selectedImage = "".toUri()
            ),
            onSelectImage = {}
        )
    }
}