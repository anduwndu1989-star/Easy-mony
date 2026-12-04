package com.example.ui.wallet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalEthioPayColors
import com.example.ui.wallet.WalletService

@Composable
fun ServicesGrid(
  onServiceClick: (WalletService) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows = WalletService.entries.chunked(3)
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        rowItems.forEach { service ->
          ServiceTile(
            service = service,
            onClick = { onServiceClick(service) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun ServiceTile(
  service: WalletService,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalEthioPayColors.current
  val (icon, iconTint, badgeBg) = serviceVisuals(service, extendedColors.brandGreen)

  ElevatedCard(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp, pressedElevation = 6.dp),
    modifier = modifier.minimumInteractiveComponentSize().testTag(service.testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier = Modifier.size(44.dp).clip(CircleShape).background(badgeBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(service.shortLabelRes),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun serviceVisuals(
  service: WalletService,
  brandGreen: Color,
): Triple<ImageVector, Color, Color> {
  val primary = MaterialTheme.colorScheme.primary
  val primaryBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
  val secondary = MaterialTheme.colorScheme.secondary
  val secondaryBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)

  return when (service) {
    WalletService.SEND_MONEY -> Triple(Icons.AutoMirrored.Rounded.Send, primary, primaryBg)
    WalletService.AIRTIME -> Triple(Icons.Rounded.PhoneAndroid, secondary, secondaryBg)
    WalletService.MERCHANT -> Triple(Icons.Rounded.Storefront, primary, primaryBg)
    WalletService.BANK_TRANSFER -> Triple(Icons.Rounded.AccountBalance, primary, primaryBg)
    WalletService.BILL_PAY -> Triple(Icons.Rounded.Lightbulb, secondary, secondaryBg)
    WalletService.DEPOSIT ->
      Triple(Icons.Rounded.AddCircle, brandGreen, brandGreen.copy(alpha = 0.16f))
  }
}
