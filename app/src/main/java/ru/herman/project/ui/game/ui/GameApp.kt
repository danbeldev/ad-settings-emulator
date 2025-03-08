package com.forntoh.twofoureight.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.forntoh.twofoureight.ui.play.PlayScreen
import com.forntoh.twofoureight.ui.theme.GameTheme
import com.google.accompanist.insets.ProvideWindowInsets
import ru.herman.project.data.ad.cas.BannerCas
import ru.herman.project.data.ad.cas.CasManager

@Composable
fun GameApp(
    manager: CasManager,
    navController: NavController,
    gameViewModel: GameViewModel = viewModel(factory = GameVieModelFactory(LocalContext.current))
) {
    val isDarkTheme by gameViewModel.isDarkTheme.collectAsState()
    val game = gameViewModel.game

    ProvideWindowInsets {
        GameTheme(darkTheme = isDarkTheme) {
            Scaffold(
                contentColor = Color(0xFFFBF8EF),
                bottomBar = {
                    Column{
                        BannerCas(
                            modifier = Modifier.fillMaxWidth()
                                .align(Alignment.CenterHorizontally)
                        )

                        Spacer(Modifier.height(80.dp))
                    }
                }
            ) { padding ->

                val score by gameViewModel.score.collectAsState()
                val highScore by gameViewModel.highScore.collectAsState()
                val moves by gameViewModel.moves.collectAsState()
                val timeElapsed by gameViewModel.playTimeInSecs.collectAsState()
                val grid by gameViewModel.grid

                PlayScreen(
                    navController = navController,
                    manager = manager,
                    score = score,
                    bestScore = highScore,
                    moves = moves,
                    timeElapsed = timeElapsed,
                    game = game,
                    grid = grid,
                    modifier = Modifier.padding(padding),
                    onNewRequest = gameViewModel::newGame,
                    onUndoRequest = gameViewModel::undoMove
                )
            }
        }
    }
}