package com.example.ui.wallet.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalEthioPayColors
import com.example.ui.wallet.CurrencyFormatter

@Composable
fun WalletHeader(
  userName: String,
  phoneNumber: String,
  balanceCents: Long,
  isBalanceHidden: Boolean,
  onToggleBalanceVisibility: () -> Unit,
  onResetWallet: () -> Unit,
  applyStatusBarPadding: Boolean,
  bottomExtraPadding: Boolean,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalEthioPayColors.current
  val headerGradient =
    Brush.linearGradient(
      colors = listOf(extendedColors.headerGradientStart, extendedColors.headerGradientEnd)
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(headerGradient)
  ) {
    // Subtle decorative radial highlights for depth
    Canvas(modifier = Modifier.matchParentSize()) {
      drawCircle(
        color = Color.White.copy(alpha = 0.06f),
        radius = size.width * 0.42f,
        center = Offset(size.width * 0.92f, size.height * 0.15f),
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.04f),
        radius = size.width * 0.28f,
        center = Offset(size.width * 0.08f, size.height * 0.85f),
      )
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
          .padding(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = if (bottomExtraPadding) 40.dp else 24.dp,
          )
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AccountBalanceWallet,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = stringResource(R.string.greeting_hello),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.82f),
            )
            Text(
              text = "$userName ($phoneNumber)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onResetWallet,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_wallet_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_reset_wallet),
              tint = Color.White.copy(alpha = 0.85f),
            )
          }

          Spacer(modifier = Modifier.width(4.dp))

          Surface(
            color = extendedColors.brandGreen,
            contentColor = extendedColors.onBrandGreen,
            shape = RoundedCornerShape(16.dp),
          ) {
            Text(
              text = stringResource(R.string.brand_badge),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Frosted Balance Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .testTag("balance_card")
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.balance_label),
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.90f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedContent(
              targetState = isBalanceHidden,
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "balance_visibility",
            ) { hidden ->
              val formattedBalance =
                if (hidden) {
                  stringResource(R.string.balance_hidden_mask)
                } else {
                  "${CurrencyFormatter.formatAmount(balanceCents)} ${stringResource(R.string.currency_etb)}"
                }
              Text(
                text = formattedBalance,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                modifier = Modifier.testTag("balance_amount_text"),
              )
            }
          }

          IconButton(
            onClick = onToggleBalanceVisibility,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("toggle_balance_button"),
          ) {
            Icon(
              imageVector =
                if (isBalanceHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
              contentDescription = stringResource(R.string.cd_toggle_balance_visibility),
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}
