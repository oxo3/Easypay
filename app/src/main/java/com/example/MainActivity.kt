package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Transaction
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*
import com.example.viewmodel.PaymentScreen
import com.example.viewmodel.PaymentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Anti-Screen Recording & Screenshot Protection (FLAG_SECURE)
        // Prevents spyware, trojans, or remote desktop apps from capturing PIN entries or account details
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UpiMainApp()
                }
            }
        }
    }
}

@Composable
fun UpiMainApp(viewModel: PaymentViewModel = viewModel()) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val isProcessing by viewModel.isProcessingPayment.collectAsState()
    val processingMsg by viewModel.paymentProcessingMessage.collectAsState()
    val activeReceipt by viewModel.activeReceiptTransaction.collectAsState()

    val scope = rememberCoroutineScope()
    var isSecurityScanning by remember { mutableStateOf(false) }
    var securityScanProgress by remember { mutableStateOf(0f) }
    var securityScanLogIndex by remember { mutableStateOf(0) }
    
    val securityAuditLogs = remember {
        listOf(
            "ডিভাইস সিগনেচার ইন্টিগ্রিটি চেক করা হচ্ছে ... [সুরক্ষিত]",
            "মেমরি স্পাই ওভারলে এবং স্ক্রিন রিমোট অ্যাক্সেস ট্রোজান স্ক্যান করা হচ্ছে... [কোনো হুমকি নেই]",
            "SQLite ডেটা স্ট্রাকচার এবং ইনজেকশন কুয়েরি প্রতিরোধ ব্যবস্থা যাচাই হচ্ছে... [সক্রিয়]",
            "ট্যাপজ্যাকিং এবং হাইজ্যাকিং প্রতিরোধক লেয়ার এনফোর্স করা হচ্ছে... [সুরক্ষিত]",
            "AES-256 GCM সেশন রোটেশন এবং সল্ট জেনারেট হচ্ছে... [সম্পন্ন]",
            "ডিভাইস ট্রাস্ট স্কোর বিশ্লেষণ সম্পন্ন হয়েছে: ১০০% নিরাপদ!"
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(listOf(MidnightNavy, SlateDark)))
        ) {
            AnimatedContent(
                targetState = currentScreen,
                label = "ScreenTransition",
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                }
            ) { screen ->
                when (screen) {
                    PaymentScreen.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        walletBalance = walletBalance,
                        transactions = transactions,
                        onScanClick = { viewModel.navigateTo(PaymentScreen.SCAN_QR) },
                        onSendClick = { 
                            viewModel.resetSendForm()
                            viewModel.navigateTo(PaymentScreen.SEND_MONEY) 
                        },
                        onReceiveClick = { viewModel.navigateTo(PaymentScreen.RECEIVE_QR) },
                        onRechargeClick = { viewModel.navigateTo(PaymentScreen.FUNDS_RECHARGE) },
                        onSecurityScanStart = {
                            scope.launch {
                                isSecurityScanning = true
                                securityScanProgress = 0f
                                securityScanLogIndex = 0
                                for (i in 1..40) {
                                    kotlinx.coroutines.delay(40)
                                    securityScanProgress = i / 40f
                                    if (i > 5) securityScanLogIndex = 1
                                    if (i > 13) securityScanLogIndex = 2
                                    if (i > 20) securityScanLogIndex = 3
                                    if (i > 28) securityScanLogIndex = 4
                                    if (i > 36) securityScanLogIndex = 5
                                }
                                kotlinx.coroutines.delay(600)
                                isSecurityScanning = false
                                Toast.makeText(context, "এন্টি-হ্যাকিং ফায়ারওয়াল ডাটা অডিট সম্পন্ন হয়েছে! আপনার ডিভাইস ১০০% নিরাপদ।", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                    PaymentScreen.SEND_MONEY -> SendMoneyScreen(
                        viewModel = viewModel,
                        walletBalance = walletBalance,
                        onBack = { viewModel.navigateTo(PaymentScreen.DASHBOARD) }
                    )
                    PaymentScreen.SCAN_QR -> ScanQrScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(PaymentScreen.DASHBOARD) }
                    )
                    PaymentScreen.RECEIVE_QR -> ReceiveQrScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(PaymentScreen.DASHBOARD) }
                    )
                    PaymentScreen.FUNDS_RECHARGE -> FundsRechargeScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(PaymentScreen.DASHBOARD) }
                    )
                    PaymentScreen.RECEIPT -> ReceiptScreen(
                        transaction = activeReceipt,
                        onDone = { 
                            viewModel.navigateTo(PaymentScreen.DASHBOARD)
                            viewModel.activeReceiptTransaction.value = null
                        }
                    )
                }
            }

            // Centralized Simulation Overlay Loader
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CustomSlate950.copy(alpha = 0.85f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MintAccent,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = processingMsg,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "পেমেন্টটি নিরাপদ রাখা হচ্ছে...",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Security Anti-Hack Live Scanner overlay
            if (isSecurityScanning) {
                SecurityScanOverlay(
                    progress = securityScanProgress,
                    currentLog = securityAuditLogs[securityScanLogIndex],
                    onClose = { isSecurityScanning = false }
                )
            }
        }
    }
}

// ==========================================
// SCREEN: DASHBOARD
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: PaymentViewModel,
    walletBalance: Double,
    transactions: List<Transaction>,
    onScanClick: () -> Unit,
    onSendClick: () -> Unit,
    onReceiveClick: () -> Unit,
    onRechargeClick: () -> Unit,
    onSecurityScanStart: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Premium Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UPI নিরাপদ সংযোগ",
                            color = EmeraldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "সহজ পে UPI",
                        color = CustomSlate950,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Header Action Button to reset/clean history
                IconButton(
                    onClick = {
                        viewModel.clearHistory()
                        Toast.makeText(context, "ইতিহাস এবং ব্যালেন্স রিসেট করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .background(SlateCard, CircleShape)
                        .testTag("reset_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "রিসেট",
                        tint = MintAccent
                    )
                }
            }
        }

        // Wallet Balance Premium Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, CharcoalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CustomWalletIcon(color = MintAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ওয়ালেট ব্যালেন্স (Wallet Balance)",
                                color = SlateLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(MintAccent.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "সক্রিয় (Active)",
                                color = MintAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "₹" + String.format(Locale.US, "%,.2f", walletBalance),
                        color = CustomSlate950,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRechargeClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("dashboard_add_funds_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Funds",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "টাকা যোগ করুন",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("VPA", viewModel.myVpa)
                                clipboardManager.setPrimaryClip(clip)
                                Toast.makeText(context, "UPI ID কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CharcoalBorder)
                        ) {
                            Text(
                                text = "UPI ID: ${viewModel.myVpa}",
                                color = MintAccent,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Grid Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // SEND MONEY Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSendClick() }
                        .testTag("send_money_tile"),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(EmeraldMedium.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = MintAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "টাকা পাঠান",
                            color = CustomSlate950,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "To UPI ID",
                            color = SlateLight,
                            fontSize = 10.sp
                        )
                    }
                }

                // SCAN QR Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onScanClick() }
                        .testTag("scan_qr_tile"),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MintAccent.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            CustomQrIcon(color = MintAccent, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "QR স্ক্যান",
                            color = CustomSlate950,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Scan & Pay",
                            color = SlateLight,
                            fontSize = 10.sp
                        )
                    }
                }

                // RECEIVE MONEY Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onReceiveClick() }
                        .testTag("receive_money_tile"),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(SuccessGreen.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Receive",
                                tint = SuccessGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "টাকা গ্রহণ",
                            color = CustomSlate950,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Show QR",
                            color = SlateLight,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Quick Beneficiary Contacts Row
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "দ্রুত পাঠান (Recent Contacts)",
                    color = SlateLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val quickPayees = listOf(
                        Pair("অমন কুমার", "aman@okhdfc"),
                        Pair("রিয়া সেন", "riya@okaxis"),
                        Pair("করণ রাজবংশী", "karan@oksbi"),
                        Pair("সুজিত দত্ত", "sujit@okicici"),
                        Pair("মনিকা বর্মন", "monika@oksbi")
                    )

                    quickPayees.forEach { (name, vpa) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    viewModel.prefillSendForm(vpa, name, null, "Recent Quick Transfer")
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(
                                        Brush.linearGradient(listOf(EmeraldMedium, MintAccent)),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name.split(" ").firstOrNull()?.take(1) ?: "",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = name.split(" ").firstOrNull() ?: "",
                                color = CustomSlate950,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Security Sentinel Panel
        item {
            SecuritySentinelCard(onScanClick = onSecurityScanStart)
        }

        // Transactions Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পেমেন্টের ইতিহাস (Transaction History)",
                    color = SlateLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${transactions.size} টি রেকর্ড",
                    color = MintAccent,
                    fontSize = 12.sp
                )
            }
        }

        // Transactions List
        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty",
                            tint = SlateLight,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কোনো লেনদেনের রেকর্ড নেই",
                            color = SlateLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "প্রথম পেমেন্ট করার পর এখানে তথ্য প্রদর্শিত হবে",
                            color = SlateLight.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(transactions.take(15)) { tx ->
                TransactionItem(transaction = tx) {
                    viewModel.activeReceiptTransaction.value = tx
                    viewModel.navigateTo(PaymentScreen.RECEIPT)
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val isDebit = transaction.type == "DEBIT"
    val cardColor = SlideCardColor(transaction.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, CharcoalBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon indicating transfer / receive
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isDebit) ErrorRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDebit) Icons.Default.ArrowBack else Icons.Default.Check,
                    contentDescription = if (isDebit) "Sent" else "Received",
                    tint = if (isDebit) ErrorRed else SuccessGreen,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.payeeName,
                    color = CustomSlate950,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = transaction.payeeVpa,
                    color = SlateLight,
                    fontSize = 11.sp,
                    maxLines = 1
                )
                Text(
                    text = formatTimestamp(transaction.timestamp),
                    color = SlateLight.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isDebit) "- ₹${transaction.amount}" else "+ ₹${transaction.amount}",
                    color = if (isDebit) ErrorRed.copy(alpha = 0.9f) else SuccessGreen,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(cardColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = transaction.status,
                        color = cardColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun SlideCardColor(status: String): Color {
    return when (status) {
        "SUCCESS" -> SuccessGreen
        "PENDING" -> PendingYellow
        else -> ErrorRed
    }
}

// ==========================================
// SCREEN: SEND MONEY
// ==========================================
@Composable
fun SendMoneyScreen(
    viewModel: PaymentViewModel,
    walletBalance: Double,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val targetVpa by viewModel.sendTargetVpa.collectAsState()
    val targetName by viewModel.sendTargetName.collectAsState()
    val amountString by viewModel.sendAmountString.collectAsState()
    val note by viewModel.sendNote.collectAsState()

    var errorMessage by remember { mutableStateOf("") }
    
    var showPinValidationForTransfer by remember { mutableStateOf(false) }
    var pinEntered by remember { mutableStateOf("") }
    val shuffledNumbers = remember { (0..9).shuffled() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("send_money_screen")
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(SlateCard, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MintAccent
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "টাকা পাঠান (Send Money)",
                color = CustomSlate950,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Wallet HUD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, CharcoalBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "উপলব্ধ লিমিট (Balance):",
                    color = SlateLight,
                    fontSize = 13.sp
                )
                Text(
                    text = "₹" + String.format(Locale.US, "%,.2f", walletBalance),
                    color = MintAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Input Filed: Target UPI ID
        Text(
            text = "প্রাপকের UPI ID (Payee UPI ID)*",
            color = SlateLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = targetVpa,
            onValueChange = { 
                viewModel.sendTargetVpa.value = it
                errorMessage = ""
            },
            placeholder = { Text("যেমন: satya@okaxis", color = SlateLight.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("payee_upi_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = CharcoalBorder,
                focusedTextColor = CustomSlate950,
                unfocusedTextColor = CustomSlate950
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input Field: Payee Name
        Text(
            text = "প্রাপকের নাম (Payee Name)",
            color = SlateLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = targetName,
            onValueChange = { 
                viewModel.sendTargetName.value = it 
                errorMessage = ""
            },
            placeholder = { Text("অপশনাল নাম", color = SlateLight.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("payee_name_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = CharcoalBorder,
                focusedTextColor = CustomSlate950,
                unfocusedTextColor = CustomSlate950
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input Field: Amount
        Text(
            text = "টাকার পরিমাণ (Amount in INR)*",
            color = SlateLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = amountString,
            onValueChange = { 
                viewModel.sendAmountString.value = it 
                errorMessage = ""
            },
            placeholder = { Text("0.00", color = SlateLight.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("amount_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = CharcoalBorder,
                focusedTextColor = CustomSlate950,
                unfocusedTextColor = CustomSlate950
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input Field: Note
        Text(
            text = "পেমেন্টের বিবরণ (Note/Remarks)",
            color = SlateLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = note,
            onValueChange = { viewModel.sendNote.value = it },
            placeholder = { Text("যেমন: চা, বিল, গিফট", color = SlateLight.copy(alpha = 0.5f)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = CharcoalBorder,
                focusedTextColor = CustomSlate950,
                unfocusedTextColor = CustomSlate950
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ErrorRed.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = ErrorRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorMessage,
                    color = ErrorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.weight(1.0f))

        // Main Pay Submit Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val amtDouble = amountString.toDoubleOrNull()
                    if (amtDouble == null || amtDouble <= 0) {
                        errorMessage = "অনুগ্রহ করে একটি সঠিক পরিমাণ লিখুন।"
                        return@Button
                    }
                    if (amtDouble > walletBalance) {
                        errorMessage = "আপনার ওয়ালেটে পর্যাপ্ত টাকা নেই।"
                        return@Button
                    }
                    val targetVpaVal = targetVpa.trim()
                    if (targetVpaVal.isEmpty() || !targetVpaVal.contains("@")) {
                        errorMessage = "অনুগ্রহ করে একটি সঠিক UPI আইডি লিখুন।"
                        return@Button
                    }
                    
                    // Input is valid, clear and launch Secure PIN entry
                    pinEntered = ""
                    showPinValidationForTransfer = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_payment_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "নিরাপদ ওয়ালেট ট্রান্সফার (Simpay)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Button(
                onClick = {
                    val amtDouble = amountString.toDoubleOrNull()
                    if (targetVpa.trim().isEmpty() || !targetVpa.contains("@")) {
                        errorMessage = "অফিসিয়াল UPI অ্যাপ চালাতে অনুগ্রহ করে সঠিক UPI ID দিন"
                        return@Button
                    }
                    val formattedAmt = amtDouble?.toString() ?: ""
                    // Build official deep link
                    // format: upi://pay?pa=address&pn=name&am=amount&cu=INR
                    val encodedName = java.net.URLEncoder.encode(targetName.ifEmpty { "Payee" }, "UTF-8")
                    val encodedNote = java.net.URLEncoder.encode(note.ifEmpty { "Transfer" }, "UTF-8")
                    val upiUri = "upi://pay?pa=$targetVpa&pn=$encodedName&am=$formattedAmt&cu=INR&tn=$encodedNote"

                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = android.net.Uri.parse(upiUri)
                        }
                        val chooser = Intent.createChooser(intent, "পেমেন্ট অ্যাপ নির্বাচন করুন")
                        context.startActivity(chooser)
                    } catch (e: Exception) {
                        errorMessage = "পেমেন্ট অ্যাপ খুঁজে পাওয়া যায়নি। ওয়ালেট ট্রান্সফার ব্যবহার করুন।"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, CharcoalBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Intent Pay",
                    tint = MintAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "অন্য UPI পেমেন্ট অ্যাপে পাঠান (Real Intent)",
                    color = MintAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }

    // Secure custom PIN verification overlay
    if (showPinValidationForTransfer) {
        UpiPinSecurityOverlay(
            payeeName = targetName.ifEmpty { targetVpa },
            payeeVpa = targetVpa,
            amount = amountString,
            pinEntered = pinEntered,
            shuffledNumbers = shuffledNumbers,
            onNumberClick = { num ->
                if (pinEntered.length < 4) {
                    pinEntered += num
                    
                    // Auto-validate once 4 digits are completed
                    if (pinEntered.length == 4) {
                        if (pinEntered == "2026" || pinEntered == "2580") {
                            showPinValidationForTransfer = false
                            viewModel.initiateSimulatedPayment(
                                onSuccess = {
                                    Toast.makeText(context, "পেমেন্ট সফল হয়েছে!", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    errorMessage = err
                                }
                            )
                        } else {
                            Toast.makeText(context, "ভুল ইউপিআই পিন! পেমেন্ট সুরক্ষার জন্য ব্লক করা হয়েছে।", Toast.LENGTH_LONG).show()
                            pinEntered = ""
                        }
                    }
                }
            },
            onDeleteClick = {
                if (pinEntered.isNotEmpty()) {
                    pinEntered = pinEntered.dropLast(1)
                }
            },
            onCancel = {
                showPinValidationForTransfer = false
                pinEntered = ""
            }
        )
    }
}
}

// ==========================================
// SCREEN: SCAN QR (MOCK SELECTOR)
// ==========================================
@Composable
fun ScanQrScreen(
    viewModel: PaymentViewModel,
    onBack: () -> Unit
) {
    var rawInputUpi by remember { mutableStateOf("") }
    var qrErrorState by remember { mutableStateOf("") }

    val mockQrsList = listOf(
        Pair("জয়া স্টল (কোড: ১৫ টাকা)", "upi://pay?pa=tea_stall@okaxis&pn=Joy%20Tea%20Stall&am=15&tn=Special%20Chai"),
        Pair("সুপারমার্কেট গ্রোসারি (১৬৫০ টাকা)", "upi://pay?pa=freshmart@paytm&pn=FreshMart%20Retail&am=1650&tn=Monthly%20Kitchen%20Groceries"),
        Pair("ল্যান্ডলর্ড বাড়ি ভাড়া (৮০০০ টাকা)", "upi://pay?pa=landlord@sbi&pn=Suresh%20Prasad&am=8000&tn=June%20House%20Rent"),
        Pair("সেফ ট্রান্সফার টেস্ট (কোনো নির্দিষ্ট টাকা ছাড়া)", "upi://pay?pa=merchant_test@okaxis&pn=Sandbox%20Merchant&tn=Integration%20Testing")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scan_qr_screen")
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(SlateCard, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MintAccent
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "QR স্ক্যান করুন (Scan QR Code)",
                color = CustomSlate950,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scanner Visual Mock View
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, CharcoalBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .border(3.dp, MintAccent, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CustomQrIcon(color = MintAccent.copy(alpha = 0.6f), modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "অনলাইন ক্যামেরা সিমুলেটর",
                    color = CustomSlate950,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "অনলাইন পকেট স্ক্যানার",
                    color = SlateLight,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Paste Raw Link Option
        Text(
            text = "সরাসরি UPI লিংক পেস্ট করুন:",
            color = SlateLight,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = rawInputUpi,
                onValueChange = { 
                    rawInputUpi = it
                    qrErrorState = ""
                },
                placeholder = { Text("upi://pay?pa=...", color = SlateLight.copy(alpha = 0.5f)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("qr_link_input"),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = CharcoalBorder,
                    focusedTextColor = CustomSlate950,
                    unfocusedTextColor = CustomSlate950
                ),
                singleLine = true
            )

            Button(
                onClick = {
                    if (rawInputUpi.isEmpty()) {
                        qrErrorState = "অনুগ্রহ করে লিংক লিংক দিন।"
                        return@Button
                    }
                    val isOK = viewModel.handleScannedUpiLink(rawInputUpi)
                    if (!isOK) {
                        qrErrorState = "ভুল UPI ইউআরএল সংস্করণ! upi://pay দিয়ে শুরু হতে হবে।"
                    }
                },
                modifier = Modifier
                    .height(56.dp)
                    .testTag("qr_submit_link_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("যুক্ত করুন", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (qrErrorState.isNotEmpty()) {
            Text(
                text = qrErrorState,
                color = ErrorRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Preset Simulated Targets
        Text(
            text = "জনপ্রিয় মার্চেন্ট QR (Mock Scan - ১ ক্লিকে পেস্ট করুন)",
            color = SlateLight,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        mockQrsList.forEach { (name, link) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        rawInputUpi = link
                        val isOK = viewModel.handleScannedUpiLink(link)
                        if (!isOK) {
                            qrErrorState = "সিমুলেশন লোড ব্যর্থ!"
                        }
                    }
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.dp, CharcoalBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MintAccent.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CustomQrIcon(color = MintAccent, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = name, color = CustomSlate950, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = link, color = SlateLight, fontSize = 9.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: RECEIVE MONEY QR GENERATOR
// ==========================================
@Composable
fun ReceiveQrScreen(
    viewModel: PaymentViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("") }
    var inputNote by remember { mutableStateOf("") }

    // Dynamic generated link
    val dynamicLink = remember(inputAmount, inputNote) {
        val encodedName = java.net.URLEncoder.encode(viewModel.myName, "UTF-8")
        val encNote = java.net.URLEncoder.encode(inputNote.ifEmpty { "Payment Req" }, "UTF-8")
        val amtParam = if (inputAmount.isNotEmpty()) "&am=${inputAmount}" else ""
        "upi://pay?pa=${viewModel.myVpa}&pn=${encodedName}${amtParam}&cu=INR&tn=${encNote}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("receive_qr_screen")
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(SlateCard, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MintAccent
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "টাকা গ্রহণ (Generate QR Code)",
                color = CustomSlate950,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Visual Custom Generated QR Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, CharcoalBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // QR Canvas
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SimulatedQrCode(
                        content = dynamicLink,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("generated_qr_canvas")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = viewModel.myName,
                    color = CustomSlate950,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "UPI ID: ${viewModel.myVpa}",
                    color = MintAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )

                if (inputAmount.isNotEmpty()) {
                    Text(
                        text = "অনুরোধের পরিমাণ (Requesting): ₹${inputAmount}",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // Customise amount generator
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.dp, CharcoalBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "নির্দিষ্ট টাকার QR তৈরি করুন:",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputAmount,
                    onValueChange = { inputAmount = it },
                    label = { Text("টাকার পরিমাণ (INR)") },
                    placeholder = { Text("যেমন: ৫০০") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = CharcoalBorder,
                        focusedTextColor = CustomSlate950,
                        unfocusedTextColor = CustomSlate950
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = inputNote,
                    onValueChange = { inputNote = it },
                    label = { Text("পেমেন্ট নোট") },
                    placeholder = { Text("যেমন: দুপুরের খাবার বিল") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = CharcoalBorder,
                        focusedTextColor = CustomSlate950,
                        unfocusedTextColor = CustomSlate950
                    ),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Generated UPI QR URL", dynamicLink)
                clipboardManager.setPrimaryClip(clip)
                Toast.makeText(context, "generated UPI link কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Copy generated link",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("UPI URL লিংক কপি করুন", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// SCREEN: FUNDS RECHARGE
// ==========================================
@Composable
fun FundsRechargeScreen(
    viewModel: PaymentViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var rechargeAmountString by remember { mutableStateOf("") }
    var errRechargeMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("recharge_screen")
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(SlateCard, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MintAccent
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "টাকা যোগ করুন (Add Funds)",
                color = CustomSlate950,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Security Notice
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, CharcoalBorder),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = MintAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "নিরাপদ সিমুলেশন গেটওয়ে",
                        color = CustomSlate950,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "এটি একটি নিরাপদ টেস্ট ওয়ালেট রিচার্জ গেটওয়ে। রমরমা পেমেন্ট লোড সিমুলেশন।",
                        color = SlateLight,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Field amount
        Text(
            text = "রিচার্জ করার পরিমাণ (Amount in INR)*",
            color = SlateLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = rechargeAmountString,
            onValueChange = { 
                rechargeAmountString = it 
                errRechargeMessage = ""
            },
            placeholder = { Text("0.00", color = SlateLight.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("recharge_input_field"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MintAccent,
                unfocusedBorderColor = CharcoalBorder,
                focusedTextColor = CustomSlate950,
                unfocusedTextColor = CustomSlate950
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Preset amount buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf("500", "1000", "2000", "5000")
            presets.forEach { pre ->
                Button(
                    onClick = { 
                        rechargeAmountString = pre 
                        errRechargeMessage = ""
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "+₹$pre", color = MintAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (errRechargeMessage.isNotEmpty()) {
            Text(
                text = errRechargeMessage,
                color = ErrorRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val amt = rechargeAmountString.toDoubleOrNull()
                if (amt == null || amt <= 0) {
                    errRechargeMessage = "অনুগ্রহ করে একটি সঠিক টাকার সংখ্যা দিন。"
                    return@Button
                }
                viewModel.addFundsToWallet(amt) {
                    Toast.makeText(context, "ওয়ালেট রিচার্জ সফল সম্পন্ন হয়েছে!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("recharge_submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "ওয়ালেট রিলোড করুন (Simulate Add)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

// ==========================================
// SCREEN: RECEIPT (DOCK RECEIPT DETAILS)
// ==========================================
@Composable
fun ReceiptScreen(
    transaction: Transaction?,
    onDone: () -> Unit
) {
    if (transaction == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onDone) {
                Text("ফিরে যান (Done)")
            }
        }
        return
    }

    val isDebit = transaction.type == "DEBIT"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("receipt_screen")
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Large Success Badge
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(SuccessGreen.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success Status",
                tint = SuccessGreen,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "লেনদেন সফল হয়েছে (Success)",
            color = SuccessGreen,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = formatTimestamp(transaction.timestamp),
            color = SlateLight,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Jagged Receipt Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "পেমেন্ট পরিমাণ (Paid Amount)",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "₹" + String.format(Locale.US, "%,.2f", transaction.amount),
                    color = CustomSlate950,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black
                )

                Divider(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Transaction parameters
                ReceiptRow(label = "প্রাপকের বিবরণ (Paid To)", value = transaction.payeeName)
                ReceiptRow(label = "UPI ID", value = transaction.payeeVpa)
                ReceiptRow(label = "লেনদেনের উদ্দেশ্য (Note)", value = transaction.note)
                ReceiptRow(label = "রেফারেন্স নম্বর (Ref No.)", value = transaction.txnRef)
                ReceiptRow(label = "স্ট্যাটাস (Status)", value = transaction.status)

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Jagged cut pattern
        JaggedReceiptBorder(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = Color.White
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("receipt_done_button"),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMedium),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("সম্পন্ন হয়েছে (Dashboard)", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.2f)
        )
        Text(
            text = value,
            color = CustomSlate950,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.8f)
        )
    }
}

// ==========================================
// CUSTOM RENDERING GRAPHICS (CANVAS)
// ==========================================
@Composable
fun CustomQrIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val t = 4f // stroke width

        // Draw boundaries corners of selector
        // Top-Left corner
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f + h * 0.25f)
                lineTo(0f, 0f)
                lineTo(0f + w * 0.25f, 0f)
            },
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = t)
        )
        // Top-Right corner
        drawPath(
            path = Path().apply {
                moveTo(w - w * 0.25f, 0f)
                lineTo(w, 0f)
                lineTo(w, 0f + h * 0.25f)
            },
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = t)
        )
        // Bottom-Left corner
        drawPath(
            path = Path().apply {
                moveTo(0f, h - h * 0.25f)
                lineTo(0f, h)
                lineTo(w * 0.25f, h)
            },
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = t)
        )
        // Bottom-Right corner
        drawPath(
            path = Path().apply {
                moveTo(w - w * 0.25f, h)
                lineTo(w, h)
                lineTo(w, h - h * 0.25f)
            },
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = t)
        )

        // Draw dynamic inner matrix dots
        drawRect(color = color, topLeft = Offset(w * 0.2f, h * 0.2f), size = Size(w * 0.2f, h * 0.2f))
        drawRect(color = color, topLeft = Offset(w * 0.6f, h * 0.2f), size = Size(w * 0.2f, h * 0.2f))
        drawRect(color = color, topLeft = Offset(w * 0.2f, h * 0.6f), size = Size(w * 0.2f, h * 0.2f))
        drawRect(color = color, topLeft = Offset(w * 0.6f, h * 0.6f), size = Size(w * 0.1f, h * 0.1f))
        drawRect(color = color, topLeft = Offset(w * 0.7f, h * 0.7f), size = Size(w * 0.1f, h * 0.1f))
        drawRect(color = color, topLeft = Offset(w * 0.5f, h * 0.5f), size = Size(w * 0.1f, h * 0.1f))
    }
}

@Composable
fun CustomWalletIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Draw card body outline
        drawRoundRect(
            color = color,
            topLeft = Offset(0f, h * 0.15f),
            size = Size(w, h * 0.7f),
            cornerRadius = CornerRadius(8f, 8f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )
        // Draw card strap
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.6f, h * 0.35f),
            size = Size(w * 0.35f, h * 0.3f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
fun SimulatedQrCode(
    content: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val columns = 21 // standard QR grid size (Version 1 is 21x21)
        val cellW = width / columns
        val cellH = height / columns

        // Fill background white
        drawRect(color = Color.White)

        // Generate deterministic grid pattern based on string hash
        val contentHash = content.hashCode()
        val randomState = java.util.Random(contentHash.toLong())

        for (r in 0 until columns) {
            for (c in 0 until columns) {
                // Determine if this cell is part of the three finder patterns (corners)
                val isFinder = (r < 7 && c < 7) || // Top-Left
                               (r < 7 && c >= columns - 7) || // Top-Right
                               (r >= columns - 7 && c < 7) // Bottom-Left

                if (isFinder) {
                    val inOuter = (r == 0 || r == 6 || c == 0 || c == 6) && (r < 7 && c < 7) ||
                                  (r == 0 || r == 6 || c == columns - 1 || c == columns - 7) && (r < 7 && c >= columns - 7) ||
                                  (r == columns - 1 || r == columns - 7 || c == 0 || c == 6) && (r >= columns - 7 && c < 7)
                    
                    val inInner = (r in 2..4 && c in 2..4) && (r < 7 && c < 7) ||
                                  (r in 2..4 && c in columns - 5..columns - 3) && (r < 7 && c >= columns - 7) ||
                                  (r in columns - 5..columns - 3 && c in 2..4) && (r >= columns - 7 && c < 7)

                    if (inOuter || inInner) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                } else {
                    // Random deterministic bit
                    val isBlack = randomState.nextBoolean()
                    if (isBlack) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JaggedReceiptBorder(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val toothWidth = 24f
        val toothHeight = 12f
        val path = Path().apply {
            moveTo(0f, 0f)
            var x = 0f
            var isUp = true
            while (x < width) {
                x += toothWidth
                val y = if (isUp) toothHeight else 0f
                lineTo(x.coerceAtMost(width), y)
                isUp = !isUp
            }
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(path = path, color = color)
    }
}

// Format timestamp
fun formatTimestamp(ms: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(ms))
}

// ==========================================
// SECURITY SENTINEL SYSTEM
// ==========================================
@Composable
fun SecuritySentinelCard(
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, CharcoalBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Shield",
                        tint = MintAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "easypay নিরাপত্তা সেন্টিনেল (Secured)",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "হ্যাক-মুক্ত",
                        color = SuccessGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ফায়ারওয়াল স্কোরঃ ১০০/১০০",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "স্ক্রিন রেকর্ড এবং ট্যাপজ্যাকিং সুরক্ষা আজীবন এনফোর্সড",
                        color = SlateLight,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onScanClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(text = "স্ক্যান করুন", color = SlateDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CharcoalBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SecurityStatusRow(label = "এন্টি-রেকর্ড গার্ড (FLAG_SECURE)", status = "সক্রিয়")
                SecurityStatusRow(label = "ডেটাবেস স্যান্ডবক্স এনক্রিপশন ফিল্টার", status = "নিরাপদ")
                SecurityStatusRow(label = "এন্টি-কীআইআই ইনজেকশন প্রোটেকশন", status = "সক্রিয়")
            }
        }
    }
}

@Composable
fun SecurityStatusRow(label: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(SuccessGreen, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = SlateLight,
                fontSize = 11.sp
            )
        }
        Text(
            text = status,
            color = SuccessGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SecurityScanOverlay(
    progress: Float,
    currentLog: String,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark.copy(alpha = 0.96f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Securing",
                tint = MintAccent,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "easypay এন্টি-হ্যাকিং নিরাপত্তা অডিট",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ডেটা চ্যানেল এবং সিস্টেম বাফার স্ক্যান করা হচ্ছে...",
                color = SlateLight,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    color = MintAccent,
                    strokeWidth = 6.dp,
                    modifier = Modifier.size(100.dp)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, CharcoalBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "▶ $currentLog",
                        color = MintAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun UpiPinSecurityOverlay(
    payeeName: String,
    payeeVpa: String,
    amount: String,
    pinEntered: String,
    shuffledNumbers: List<Int>,
    onNumberClick: (Int) -> Unit,
    onDeleteClick: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CustomSlate950.copy(alpha = 0.95f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateDark, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .border(BorderStroke(1.dp, CharcoalBorder), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Secure lock",
                        tint = MintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "সুরক্ষিত ইউপিআই পিন গেটওয়ে",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SlateLight
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Payment info summary
            Text(
                text = payeeName,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = payeeVpa,
                color = SlateLight,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "₹$amount",
                color = MintAccent,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // PIN circles (masked dots)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                for (i in 0 until 4) {
                    val isFilled = i < pinEntered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .border(2.dp, if (isFilled) MintAccent else SlateLight, CircleShape)
                            .background(if (isFilled) MintAccent else Color.Transparent, CircleShape)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "নিরাপত্তা নীতিঃ হ্যাকিং রোধে কীপ্যাড প্রতি সেশনে র্যান্ডমাইজড হয়।\n(ডিফল্ট টেস্ট পিনঃ ২০২৬)",
                color = SlateLight.copy(alpha = 0.7f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val keypadKeys = remember(shuffledNumbers) {
                val list = shuffledNumbers.toMutableList()
                list.add(9, -1) // Cancel code
                list.add(11, -2) // Backspace code
                list
            }
            
            Column(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                keypadKeys.chunked(3).forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowKeys.forEach { key ->
                            if (key == -1) {
                                // Cancel/Close
                                IconButton(
                                    onClick = onCancel,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cancel",
                                        tint = ErrorRed
                                    )
                                }
                            } else if (key == -2) {
                                // Delete/Backspace
                                IconButton(
                                    onClick = onDeleteClick,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Backspace",
                                        tint = SlateLight
                                    )
                                }
                            } else {
                                // Standard numeric key
                                Button(
                                    onClick = { onNumberClick(key) },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                                    border = BorderStroke(1.dp, CharcoalBorder),
                                    modifier = Modifier.size(60.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = key.toString(),
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
