package ru.herman.project.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.herman.project.common.RootUtils.setClipboard
import ru.herman.project.common.getUUID

enum class ModernAppScreenState(
    val title: String,
    val message: String,
    val icon: ImageVector,
    val iconColor: @Composable () -> Color,
) {
    BLOCK_VPN(
        title = "Запрещено использовать VPN",
        message = "Для работы приложения необходимо отключить VPN.",
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.error }
    ),
    BLOCK_ROOT(
        title = "Запрещено использовать Root права",
        message = "Для корректной работы необходимо отключить Root права на устройстве.",
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.error }
    ),
    BLOCK_IP_ADDRESS(
        title = "Используется на другом устройстве",
        message = "Приложение с таким же IP-адресом уже используется на другом устройстве.",
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.secondary }
    ),
    BLOCK_MACRO_DROID(
        title = "MacroDroid заблокирован",
        message = "Автоматизация через MacroDroid не поддерживается.",
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.secondary }
    ),
    BLOCK_EMULATOR(
        title = "Запрещено использование эмулятора",
        message = "Приложение не поддерживает запуск на эмуляторах.",
        icon = Icons.Filled.Warning,
        iconColor = { MaterialTheme.colorScheme.tertiary }
    )
}

@Composable
fun ModernAppScreen(state: ModernAppScreenState?, onDismiss: () -> Unit = {}) {
    state?.let {
        BackHandler { }
        StateAlertDialog(
            title = state.title,
            message = state.message,
            icon = state.icon,
            iconColor = state.iconColor(),
            state = state,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun StateAlertDialog(
    title: String,
    message: String,
    icon: ImageVector,
    iconColor: Color,
    state: ModernAppScreenState,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            if (state == ModernAppScreenState.BLOCK_VPN) {
                Button(onClick = {
                    setClipboard(context, context.getUUID())
                }) {
                    Text(text = "ID: ${context.getUUID()}")
                }
            }
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(35.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    )
}
