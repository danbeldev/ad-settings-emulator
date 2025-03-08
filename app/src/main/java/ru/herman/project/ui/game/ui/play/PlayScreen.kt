package com.forntoh.twofoureight.ui.play

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.forntoh.twofoureight.model.Game
import com.forntoh.twofoureight.ui.components.Footer
import com.forntoh.twofoureight.ui.components.GameBoard
import com.forntoh.twofoureight.ui.components.Header
import com.forntoh.twofoureight.ui.components.setAdMode
import com.forntoh.twofoureight.ui.theme.Padding
import com.google.accompanist.insets.statusBarsPadding
import ru.herman.project.data.ad.cas.CasManager

@Composable
fun PlayScreen(
    manager: CasManager,
    navController: NavController,
    score: Int,
    bestScore: Int,
    moves: Int,
    game: Game,
    grid: List<IntArray>,
    timeElapsed: Long,
    modifier: Modifier = Modifier,
    onNewRequest: () -> Unit = {},
    onUndoRequest: () -> Unit = {},
) {
    val context = LocalContext.current
    val bromocode = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .statusBarsPadding()
            .padding(Padding.large),
        verticalArrangement = Arrangement.spacedBy(Padding.large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Header(
            score = score,
            bestScore = bestScore,
            onNewRequest = onNewRequest,
            onUndoRequest = onUndoRequest,
            manager = manager,
        )

        TextField(
            value = bromocode.value,
            onValueChange = { bromocode.value = it },
            label = {
                Text(
                    text = "Промокод",
                    color = Color.Black
                )
            },
            shape = AbsoluteRoundedCornerShape(15.dp),
            colors = TextFieldDefaults.textFieldColors(
                textColor = Color.Black,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions {
                if (bromocode.value == "0987") {
                    context.setAdMode(true)
                    navController.navigate("Main")
                }else {
                    Toast.makeText(context, "Промокод не найден", Toast.LENGTH_SHORT).show()
                }
            }
        )

        GameBoard(
            grid = grid,
            onSwipe = game::swipe
        )

        Spacer(modifier = Modifier.weight(1f))

        Footer(
            moves = moves,
            secondsElapsed = timeElapsed
        )
    }
}