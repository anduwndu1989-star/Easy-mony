package com.example.ui.wallet.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.repository.WalletRepository
import com.example.ui.theme.LocalEthioPayColors
import com.example.ui.wallet.CurrencyFormatter
import com.example.ui.wallet.TransactionFilter

@Composable
fun TransactionsHeader(
  selectedFilter: TransactionFilter,
  onSelectFilter: (TransactionFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
    Text(
      text = stringResource(R.string.recent_transactions_title),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TransactionFilter.entries.forEach { filter ->
        val selected = filter == selectedFilter
        FilterChip(
          selected = selected,
          onClick = { onSelectFilter(filter) },
          label = {
            Text(
              text = stringResource(filter.labelRes),
              style = MaterialTheme.typography.labelMedium,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag(filter.testTag),
        )
      }
    }
  }
}

@Composable
fun TransactionItemCard(
  transaction: TransactionEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extendedColors = LocalEthioPayColors.current
  val amountColor =
    if (transaction.isCredit) extendedColors.creditText else extendedColors.debitText
  val iconBg =
    if (transaction.isCredit) extendedColors.creditContainer else extendedColors.debitContainer
  val sign = if (transaction.isCredit) "+" else "-"
  val formattedAmount =
    "$sign${CurrencyFormatter.formatAmount(transaction.amountCents)} ${stringResource(R.string.currency_birr)}"

  ElevatedCard(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .minimumInteractiveComponentSize()
        .testTag("tx_item_${transaction.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier.size(42.dp).clip(CircleShape).background(iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = transactionIcon(transaction.serviceKey, transaction.isCredit),
            contentDescription = null,
            tint = amountColor,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = transaction.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = transaction.displayTime,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Text(
        text = formattedAmount,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = amountColor,
      )
    }
  }
}

@Composable
fun EmptyTransactionsCard(modifier: Modifier = Modifier) {
  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors =
      CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_tx_1796394534309),
        contentDescription = stringResource(R.string.empty_transactions_title),
        modifier = Modifier.size(120.dp).clip(RoundedCornerShape(16.dp)),
        contentScale = ContentScale.Crop,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.empty_transactions_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.empty_transactions_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private fun transactionIcon(serviceKey: String, isCredit: Boolean): ImageVector {
  return when (serviceKey) {
    WalletRepository.SERVICE_SEND_MONEY -> Icons.AutoMirrored.Rounded.Send
    WalletRepository.SERVICE_AIRTIME -> Icons.Rounded.PhoneAndroid
    WalletRepository.SERVICE_MERCHANT -> Icons.Rounded.Storefront
    WalletRepository.SERVICE_BANK_TRANSFER -> Icons.Rounded.AccountBalance
    WalletRepository.SERVICE_BILL_PAY -> Icons.Rounded.Lightbulb
    WalletRepository.SERVICE_DEPOSIT -> Icons.Rounded.AddCircle
    WalletRepository.SERVICE_INITIAL_BANK -> Icons.Rounded.ArrowDownward
    else -> if (isCredit) Icons.Rounded.ArrowDownward else Icons.AutoMirrored.Rounded.Send
  }
}
