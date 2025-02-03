package ru.herman.project.ui.screens.greenMoney

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequestType
import ru.herman.project.data.network.main.PaymentType
import ru.herman.project.ui.theme.tintColor

data class Field(
    val label: String,
    val keyboardType: KeyboardType = KeyboardType.Text
)

@Composable
fun Wallets(
    onClick: (PaymentType) -> Unit
) {
    Text(
        text = "Выберите, куда выводить:",
        color = Color(0xFF5F6470)
    )

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        WalletCard(type = PaymentType.SBP, onClick = { onClick(it) })
        WalletCard(type = PaymentType.PhoneNumber, onClick = { onClick(it) })
    }

    Spacer(Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        WalletCard(type = PaymentType.Payeer, onClick = { onClick(it) })
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun WalletCard(
    type: PaymentType,
    onClick: (PaymentType) -> Unit
) {
    Card(
        elevation = 12.dp,
        shape = AbsoluteRoundedCornerShape(8.dp),
        backgroundColor = Color(0xFF0D1527),
        onClick = { onClick(type) }
    ) {
        Row(
            modifier = Modifier
                .width(160.dp)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(type.tintColor, AbsoluteRoundedCornerShape(8.dp))
                    .clip(AbsoluteRoundedCornerShape(8.dp))
            ) {
                if (type != PaymentType.Payeer) {
                    Icon(
                        painter = painterResource(type.icon),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(25.dp)
                    )
                } else {
                    Image(
                        painter = painterResource(type.icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(25.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = type.title,
                color = Color.White
            )

            Spacer(modifier = Modifier.width(5.dp))

            Icon(
                imageVector = Icons.Default.KeyboardDoubleArrowRight,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun MainTopBar(
    modifier: Modifier = Modifier,
    text: String,
    onBack: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackButton(
            onClick = onBack
        )

        Spacer(Modifier.width(30.dp))

        Text(
            text = text,
            fontWeight = FontWeight.W900,
            fontSize = 22.sp,
            color = Color.White
        )
    }
}

@Composable
fun BackButton(
    color: Color = tintColor,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                contentDescription = null,
                modifier = Modifier.padding(5.dp),
                tint = Color.White
            )
        }
    }
}