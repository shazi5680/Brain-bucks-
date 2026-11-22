package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.RewardTransaction
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeroIndigoEnd
import com.example.ui.theme.HeroIndigoStart
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletScreen(
    profile: UserProfile,
    transactions: List<RewardTransaction>,
    withdrawals: List<WithdrawalRequest>,
    isBusy: Boolean,
    onSubmitWithdrawal: (WithdrawalMethod, String, String, Long, () -> Unit) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(WithdrawalMethod.EASYPAISA) }
    var accountTitle by remember { mutableStateOf(profile.displayName) }
    var accountNumber by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { SimpleDateFormat("MMM dd, hh:mm a", Locale.US) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Wallet Balance Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(HeroIndigoStart, HeroIndigoEnd))
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Available Wallet Balance",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFCBD5E1)
                            )
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Rs. ${profile.walletBalancePkr} PKR",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            modifier = Modifier.testTag("wallet_balance_text")
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WalletMiniMetric(
                                label = "Level Rewards",
                                value = "Rs. ${profile.levelEarningsPkr}",
                                modifier = Modifier.weight(1f)
                            )
                            WalletMiniMetric(
                                label = "Daily Bonuses",
                                value = "Rs. ${profile.bonusEarningsPkr}",
                                modifier = Modifier.weight(1f)
                            )
                            WalletMiniMetric(
                                label = "Withdrawn",
                                value = "Rs. ${profile.totalWithdrawnPkr}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Withdrawal Request Form Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Withdraw PKR",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Minimum withdrawal: Rs. 10 PKR",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WithdrawalMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = selectedMethod == method,
                                    onClick = { selectedMethod = method },
                                    label = { Text(method.label) },
                                    modifier = Modifier.testTag("withdraw_method_${method.name}")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = accountTitle,
                            onValueChange = { accountTitle = it; formError = null },
                            label = { Text("Account Holder Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_title_input")
                        )

                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = { accountNumber = it; formError = null },
                            label = { Text("${selectedMethod.label} Account / Mobile Number") },
                            placeholder = { Text(selectedMethod.accountHint) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_number_input")
                        )

                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { value ->
                                amountInput = value.filter { it.isDigit() }
                                formError = null
                            },
                            label = { Text("Amount (PKR)") },
                            placeholder = { Text("Min 10") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_amount_input")
                        )

                        if (formError != null) {
                            Text(
                                text = formError ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralError
                            )
                        }

                        Button(
                            onClick = {
                                val parsedAmount = amountInput.toLongOrNull() ?: 0L
                                val cleanTitle = accountTitle.trim()
                                val cleanNumber = accountNumber.trim()
                                when {
                                    cleanTitle.length < 2 ->
                                        formError = "Please enter the account holder name."
                                    cleanNumber.length < 5 ->
                                        formError = "Please enter a valid account or mobile number."
                                    parsedAmount < 10L ->
                                        formError = "Minimum withdrawal is Rs. 10 PKR."
                                    parsedAmount > profile.walletBalancePkr ->
                                        formError = "Insufficient balance (Rs. ${profile.walletBalancePkr} PKR available)."
                                    else -> {
                                        onSubmitWithdrawal(
                                            selectedMethod,
                                            cleanTitle,
                                            cleanNumber,
                                            parsedAmount
                                        ) {
                                            accountNumber = ""
                                            amountInput = ""
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_withdrawal_button")
                        ) {
                            Text(
                                text = if (isBusy) "Submitting..." else "Request Withdrawal",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Withdrawal Requests Section
            item {
                Text(
                    text = "Withdrawal Requests",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (withdrawals.isEmpty()) {
                item {
                    EmptyLedgerCard(
                        title = "No withdrawals yet",
                        subtitle = "Earn Rs. 10+ PKR from puzzles or daily rewards to submit your first payout request."
                    )
                }
            } else {
                items(withdrawals, key = { it.id }) { wd ->
                    WithdrawalItemCard(wd = wd, dateFormatter = dateFormatter)
                }
            }

            // Earnings & Activity Ledger
            item {
                Text(
                    text = "Recent Wallet Ledger",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyLedgerCard(
                        title = "No activity recorded yet",
                        subtitle = "Complete your first puzzle level or claim a daily bonus to see entries here."
                    )
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TransactionItemCard(tx = tx, dateFormatter = dateFormatter)
                }
            }
        }
    }
}

@Composable
private fun WalletMiniMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WithdrawalItemCard(
    wd: WithdrawalRequest,
    dateFormatter: SimpleDateFormat
) {
    val status = wd.withdrawalStatus
    val statusColor = when (status) {
        WithdrawalStatus.PENDING -> GoldAccent
        WithdrawalStatus.PROCESSING -> Color(0xFF3B82F6)
        WithdrawalStatus.COMPLETED -> EmeraldPrimary
    }
    val dateText = (wd.createdAt ?: Timestamp.now()).toDate().let { dateFormatter.format(it) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${wd.withdrawalMethod.label} • ${wd.accountTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${wd.accountNumber} • $dateText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Rs. ${wd.amountPkr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionItemCard(
    tx: RewardTransaction,
    dateFormatter: SimpleDateFormat
) {
    val isBbDraw = tx.transactionType == TransactionType.BB_DRAW
    val isDebit = tx.amountPkr < 0L
    val dateText = (tx.createdAt ?: Timestamp.now()).toDate().let { dateFormatter.format(it) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isBbDraw -> GoldAccent.copy(alpha = 0.16f)
                            isDebit -> CoralError.copy(alpha = 0.16f)
                            else -> EmeraldPrimary.copy(alpha = 0.16f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isBbDraw -> Icons.Filled.Stars
                        isDebit -> Icons.Filled.ArrowUpward
                        else -> Icons.Filled.ArrowDownward
                    },
                    contentDescription = null,
                    tint = when {
                        isBbDraw -> GoldAccent
                        isDebit -> CoralError
                        else -> EmeraldDark
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tx.transactionType.label} • $dateText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isBbDraw -> "+${tx.bbPointsDelta} BP"
                    tx.amountPkr >= 0L -> "+Rs. ${tx.amountPkr}"
                    else -> "-Rs. ${-tx.amountPkr}"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    isBbDraw -> GoldAccent
                    isDebit -> CoralError
                    else -> EmeraldDark
                }
            )
        }
    }
}

@Composable
private fun EmptyLedgerCard(title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
