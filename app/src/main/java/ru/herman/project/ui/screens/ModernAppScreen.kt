package ru.herman.project.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.herman.project.R
import ru.herman.project.common.RootUtils.setClipboard
import ru.herman.project.common.emulator.EmulatorCheckResult
import ru.herman.project.common.getUUID

enum class ModernAppScreenState(
    @StringRes val titleRes: Int,
    @StringRes val messageRes: Int,
    val icon: ImageVector,
    val iconColor: @Composable () -> Color,
) {
    BLOCK_VPN(
        titleRes = R.string.block_vpn_title,
        messageRes = R.string.block_vpn_message,
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.error }
    ),
    BLOCK_ROOT(
        titleRes = R.string.block_root_title,
        messageRes = R.string.block_root_message,
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.error }
    ),
    BLOCK_IP_ADDRESS(
        titleRes = R.string.block_ip_address_title,
        messageRes = R.string.block_ip_address_message,
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.secondary }
    ),
    BLOCK_MACRO_DROID(
        titleRes = R.string.block_macro_droid_title,
        messageRes = R.string.block_macro_droid_message,
        icon = Icons.Filled.Error,
        iconColor = { MaterialTheme.colorScheme.secondary }
    ),
    BLOCK_EMULATOR(
        titleRes = R.string.block_emulator_title,
        messageRes = R.string.block_emulator_message,
        icon = Icons.Filled.Warning,
        iconColor = { MaterialTheme.colorScheme.tertiary }
    ),
    BLOCK_COUNTRY(
        titleRes = R.string.block_country_title,
        messageRes = R.string.block_country_message,
        icon = Icons.Filled.Warning,
        iconColor = { MaterialTheme.colorScheme.error }
    ),
}


@Composable
fun ModernAppScreen(
    state: ModernAppScreenState?,
    onDismiss: () -> Unit = {},
    isLoadingEmulator: Boolean = false,
    emulatorCheckResult: EmulatorCheckResult?
)  {
    var state by remember(state) { mutableStateOf<ModernAppScreenState?>(state) }

    LaunchedEffect(isLoadingEmulator, emulatorCheckResult) {
        if (emulatorCheckResult?.isEmulator == true)
            state = ModernAppScreenState.BLOCK_EMULATOR
    }

    state?.let { state ->
        BackHandler { }
        StateAlertDialog(
            title = stringResource(state.titleRes),
            message = stringResource(state.messageRes),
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
        containerColor = Color(0xFF1B1B1B),
        shape = AbsoluteRoundedCornerShape(80.dp),
        confirmButton = {
            if (state == ModernAppScreenState.BLOCK_VPN || state == ModernAppScreenState.BLOCK_EMULATOR) {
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
                tint = Color.White,
                modifier = Modifier.size(35.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = Color.White
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color.White
            )
        }
    )
}
