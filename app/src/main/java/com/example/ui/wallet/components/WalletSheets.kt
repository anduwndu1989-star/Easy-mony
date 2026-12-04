package com.example.ui.wallet.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.theme.LocalEthioPayColors
import com.example.ui.wallet.ActiveSheet
import com.example.ui.wallet.CurrencyFormatter
import com.example.ui.wallet.WalletService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentBottomSheet(
  sheet: ActiveSheet.Payment,
  onTargetChange: (String) -> Unit,
  onAmountChange: (String) -> Unit,
  onPinChange: (String) -> Unit,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val serviceTitle = stringResource(sheet.service.modalTitleRes)
  var showPin by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 24.dp)
    ) {
      Text(
        text = serviceTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )

      Spacer(modifier = Modifier.height(16.dp))

      val targetKeyboardType =
        when (sheet.service) {
          WalletService.SEND_MONEY,
          WalletService.AIRTIME,
          WalletService.BANK_TRANSFER -> KeyboardType.Phone
          else -> KeyboardType.Text
        }

      OutlinedTextField(
        value = sheet.targetInput,
        onValueChange = onTargetChange,
        label = { Text(stringResource(sheet.service.targetLabelRes)) },
        placeholder = { Text(stringResource(sheet.service.targetPlaceholderRes)) },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = targetKeyboardType, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("target_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = sheet.amountInput,
        onValueChange = onAmountChange,
        label = { Text(stringResource(R.string.amount_label)) },
        placeholder = { Text(stringResource(R.string.amount_placeholder)) },
        singleLine = true,
        suffix = { Text(stringResource(R.string.currency_birr)) },
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("amount_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("100", "500", "1000").forEach { preset ->
          AssistChip(
            onClick = { onAmountChange(preset) },
            label = { Text("$preset ${stringResource(R.string.currency_birr)}") },
            modifier = Modifier.testTag("preset_amount_$preset"),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = sheet.pinInput,
        onValueChange = onPinChange,
        label = { Text(stringResource(R.string.pin_label)) },
        placeholder = { Text(stringResource(R.string.pin_placeholder)) },
        singleLine = true,
        leadingIcon = { Icon(imageVector = Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(
            onClick = { showPin = !showPin },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = stringResource(R.string.pin_label),
            )
          }
        },
        visualTransformation =
          if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("pin_input"),
      )

      AnimatedVisibility(visible = sheet.errorRes != null) {
        sheet.errorRes?.let { errorRes ->
          Surface(
            color = LocalEthioPayColors.current.debitContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).testTag("payment_error_banner"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = LocalEthioPayColors.current.debitText,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(errorRes),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalEthioPayColors.current.debitText,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = { onConfirm(serviceTitle) },
        enabled = !sheet.isSubmitting,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .testTag("confirm_payment_button"),
      ) {
        if (sheet.isSubmitting) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
          )
        } else {
          Text(
            text = stringResource(R.string.btn_confirm_send),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      TextButton(
        onClick = onDismiss,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("cancel_payment_button"),
      ) {
        Text(
          text = stringResource(R.string.btn_cancel),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositBottomSheet(
  sheet: ActiveSheet.Deposit,
  onAmountChange: (String) -> Unit,
  onSourceChange: (String) -> Unit,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val defaultSource = stringResource(R.string.service_deposit_default_source)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 24.dp)
    ) {
      Text(
        text = stringResource(R.string.service_deposit_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = sheet.sourceInput,
        onValueChange = onSourceChange,
        label = { Text(stringResource(R.string.service_deposit_source_label)) },
        placeholder = { Text(defaultSource) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("deposit_source_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = sheet.amountInput,
        onValueChange = onAmountChange,
        label = { Text(stringResource(R.string.amount_label)) },
        placeholder = { Text(stringResource(R.string.amount_placeholder)) },
        singleLine = true,
        suffix = { Text(stringResource(R.string.currency_birr)) },
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("500", "1000", "2000", "5000").forEach { preset ->
          AssistChip(
            onClick = { onAmountChange(preset) },
            label = { Text(preset) },
            modifier = Modifier.testTag("deposit_preset_$preset"),
          )
        }
      }

      AnimatedVisibility(visible = sheet.errorRes != null) {
        sheet.errorRes?.let { errorRes ->
          Surface(
            color = LocalEthioPayColors.current.debitContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          ) {
            Text(
              text = stringResource(errorRes),
              style = MaterialTheme.typography.bodyMedium,
              color = LocalEthioPayColors.current.debitText,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = { onConfirm(defaultSource) },
        enabled = !sheet.isSubmitting,
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = LocalEthioPayColors.current.brandGreen,
            contentColor = LocalEthioPayColors.current.onBrandGreen,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .minimumInteractiveComponentSize()
            .testTag("confirm_deposit_button"),
      ) {
        Text(
          text = stringResource(R.string.service_deposit_confirm),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      TextButton(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text(
          text = stringResource(R.string.btn_cancel),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun TransactionReceiptDialog(
  transaction: TransactionEntity,
  onDismiss: () -> Unit,
) {
  val extendedColors = LocalEthioPayColors.current
  val amountColor =
    if (transaction.isCredit) extendedColors.creditText else extendedColors.debitText
  val sign = if (transaction.isCredit) "+" else "-"
  val formattedAmount =
    "$sign${CurrencyFormatter.formatAmount(transaction.amountCents)} ${stringResource(R.string.currency_birr)}"

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(CircleShape)
              .background(extendedColors.creditContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = extendedColors.creditText,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.receipt_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = stringResource(R.string.receipt_status_success),
            style = MaterialTheme.typography.bodySmall,
            color = extendedColors.creditText,
          )
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ReceiptRow(
          label = stringResource(R.string.receipt_amount_label),
          value = formattedAmount,
          valueColor = amountColor,
          isBold = true,
        )
        ReceiptRow(
          label = stringResource(R.string.receipt_type_label),
          value =
            if (transaction.isCredit) {
              stringResource(R.string.receipt_type_credit)
            } else {
              stringResource(R.string.receipt_type_debit)
            },
        )
        ReceiptRow(
          label = stringResource(R.string.receipt_target_label),
          value = transaction.title,
        )
        ReceiptRow(
          label = stringResource(R.string.receipt_time_label),
          value = transaction.displayTime,
        )
        ReceiptRow(
          label = stringResource(R.string.receipt_reference_label),
          value = "EP-${100000 + transaction.id}",
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("close_receipt_button"),
      ) {
        Text(stringResource(R.string.btn_close))
      }
    },
  )
}

@Composable
private fun ReceiptRow(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
  isBold: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
      color = valueColor,
    )
  }
}
