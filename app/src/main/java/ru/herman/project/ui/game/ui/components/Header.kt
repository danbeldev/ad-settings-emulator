package com.forntoh.twofoureight.ui.components

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.herman.project.R
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.data.ad.cas.InterstitialCas
import ru.herman.project.data.ad.cas.RewardCas

fun Context.setAdMode(value: Boolean) {
    val pref = getSharedPreferences("user", Context.MODE_PRIVATE)
    pref.edit()
        .putBoolean("ad_mode", value)
        .apply()
}

fun Context.getAdMode(): Boolean {
    val pref = getSharedPreferences("user", Context.MODE_PRIVATE)
    return pref.getBoolean("ad_mode", false)
}

@Composable
fun Header(
    manager: CasManager,
    score: Int,
    bestScore: Int,
    modifier: Modifier = Modifier,
    onNewRequest: () -> Unit = {},
    onUndoRequest: () -> Unit = {},
) {
    val context = LocalContext.current

    var isAd by remember { mutableStateOf(false) }

    val rewardCas = remember {
        RewardCas(
            context = context,
            manager = manager.getManager(),
            clicked = {},
            reward = {
                isAd = !isAd
            },
            shown = {},
            closed = {}
        )
    }

    val interstitialCas = remember {
        InterstitialCas(
            context = context,
            manager = manager.getManager(),
            clicked = {},
            reward = {
                isAd = !isAd
            },
            shown = {},
            closed = {}
        )
    }

    LaunchedEffect(isAd) {
        delay(60000L)
        when((0..1).random()) {
            0 -> interstitialCas.show()
            else -> rewardCas.show()
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        TileBox(
            color = Color(0xFFECCC5F),
            modifier = Modifier
                .aspectRatio(1 / 1.1f)
                .weight(1f)
        ) {
            Text(
                text = "2048",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                maxLines = 1,
                softWrap = false,
                color = Color.White
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .aspectRatio(1 / 1.1f)
                .weight(1f)
        ) {
            TileBox(
                color = Color(0xFF3D3A33),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.score),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
                Text(
                    text = score.toString(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
            }
            TileBox(
                color = Color(0xFFF75E3E),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(.7f)
                    .clickable {
                        interstitialCas.show()
                        onNewRequest()
                    }
            ) {
                Text(
                    text = stringResource(R.string.action_new),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .aspectRatio(1 / 1.1f)
                .weight(1f)
        ) {
            TileBox(
                color = Color(0xFF3D3A33),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.best),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
                Text(
                    text = bestScore.toString(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
            }
            TileBox(
                color = Color(0xFFF75E3E),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(.7f)
                    .clickable {
                        rewardCas.show()
                        onUndoRequest()
                    }
            ) {
                Text(
                    text = stringResource(R.string.action_undo),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.W900,
                    fontSize = 18.sp,
                    maxLines = 1,
                    softWrap = false,
                    color = Color.White
                )
            }
        }
    }
}