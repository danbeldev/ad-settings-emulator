package ru.herman.project.ui.screens.link

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.data.firebase.link.LinkDataStore
import ru.herman.project.data.firebase.link.models.Link
import ru.herman.project.data.firebase.link.models.LinkType
import ru.herman.project.ui.screens.admin.BaseOutlinedTextField
import ru.herman.project.ui.screens.view.BaseButton
import ru.herman.project.ui.theme.tintColor
import java.util.UUID

@Composable
fun CreateLinkScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val linkDataStore = remember(::LinkDataStore)

    var url by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(LinkType.BANNER) }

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

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BaseOutlinedTextField(
            value = url,
            label = "Ссылка",
            onValueChange = { url = it }
        )

        BaseOutlinedTextField(
            value = reward,
            label = "Награда",
            onValueChange = { reward = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        LazyRow {
            items(LinkType.entries) { item ->
                Card(
                    modifier = Modifier.padding(6.dp),
                    border = BorderStroke(2.dp, if (item == type) tintColor else Color.Transparent),
                    shape = AbsoluteRoundedCornerShape(15.dp),
                    onClick = { type = item }
                ) {
                    Text(
                        text = item.name,
                        modifier = Modifier.padding(15.dp)
                    )
                }
            }
        }

        BaseButton(text = "Сохранить") {
            try {
                linkDataStore.create(
                    Link(
                        id = UUID.randomUUID().toString(),
                        url = url,
                        reward = reward.toDouble(),
                        use = emptyList(),
                        type = type
                    ), onSuccess = {
                        navController.navigateUp()
                    })
            } catch (e: Exception) {
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}