package ru.herman.project.ui.screens.link

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.data.firebase.link.LinkDataStore
import ru.herman.project.data.firebase.link.models.Link
import ru.herman.project.ui.screens.view.BaseButton
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText

@Composable
fun LinksScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val linkDataStore = remember(::LinkDataStore)
    val links = remember<SnapshotStateList<Link>>(::mutableStateListOf)

    LaunchedEffect(key1 = Unit) {
        linkDataStore.getAll {
            links.clear()
            links.addAll(it)
        }
    }

    Image(
        bitmap = Bitmap.createScaledBitmap(
            BitmapFactory.decodeResource(context.resources, R.drawable.main_background),
            screenWidthDp,
            screenHeightDp,
            false
        ).asImageBitmap(),
        contentDescription = null,
        modifier = Modifier.size(
            width = screenWidthDp.dp,
            height = screenHeightDp.dp
        )
    )

    LazyColumn {

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                BaseButton(text = "Добавить") {
                    navController.navigate("CreateLinkScreen")
                }
            }
        }

        items(links) { item ->
            Card(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 5.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = primaryBackground.copy(0.6f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.url,
                        color = primaryText,
                        fontWeight = FontWeight.W900,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(5.dp)
                    )

                    Text(
                        text = item.reward.toString(),
                        color = primaryText,
                        modifier = Modifier.padding(5.dp)
                    )

                    Text(
                        text = item.type.name,
                        color = primaryText,
                        modifier = Modifier.padding(5.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = {
                            linkDataStore.remove(item.id, onSuccess = {
                                links.remove(item)
                            })
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }
    }
}