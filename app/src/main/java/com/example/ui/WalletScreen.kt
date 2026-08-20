package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Transaction
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(onBack: () -> Unit) {
    var upiId by remember { mutableStateOf("") }
    var withdrawalAmount by remember { mutableStateOf("") }
    
    // Mock Transactions
    val transactions = listOf(
        Transaction(id = "1", amount = 50, type = "reward", source = "spin", timestamp = System.currentTimeMillis() - 100000),
        Transaction(id = "2", amount = 10, type = "reward", source = "quiz", timestamp = System.currentTimeMillis() - 500000),
        Transaction(id = "3", amount = 200, type = "withdrawal", source = "withdrawal_upi", status = "pending", timestamp = System.currentTimeMillis() - 800000)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wallet") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                WalletCard(balance = 500, todayEarned = 60)
            }
            item {
                Text("Withdrawal Request", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
            item {
                OutlinedTextField(
                    value = withdrawalAmount,
                    onValueChange = { withdrawalAmount = it },
                    label = { Text("Amount (Points)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = { /* Submit request */ },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Submit Request")
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Transaction History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
            items(transactions) { tx ->
                TransactionItem(tx)
            }
        }
    }
}

@Composable
fun TransactionItem(tx: Transaction) {
    val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = formatter.format(Date(tx.timestamp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(tx.source.replace("_", " ").capitalize(), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(dateString, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text(
                    text = if (tx.type == "reward") "+${tx.amount}" else "-${tx.amount}",
                    fontWeight = FontWeight.Bold,
                    color = if (tx.type == "reward") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
                Text(tx.status, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
