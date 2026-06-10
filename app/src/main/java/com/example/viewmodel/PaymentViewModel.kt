package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Transaction
import com.example.data.repository.TransactionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class PaymentScreen {
    DASHBOARD,
    SEND_MONEY,
    SCAN_QR,
    RECEIVE_QR,
    FUNDS_RECHARGE,
    RECEIPT
}

class PaymentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository
    val transactions: StateFlow<List<Transaction>>

    private val sharedPrefs = application.getSharedPreferences("upi_app_prefs", Context.MODE_PRIVATE)

    // Wallet balance
    val walletBalance = MutableStateFlow(0.0)

    // Screen State
    val currentScreen = MutableStateFlow(PaymentScreen.DASHBOARD)

    // Form attributes for Send Money (can be pre-populated by scanner)
    val sendTargetVpa = MutableStateFlow("")
    val sendTargetName = MutableStateFlow("")
    val sendAmountString = MutableStateFlow("")
    val sendNote = MutableStateFlow("")

    // Transaction active status simulation states
    val isProcessingPayment = MutableStateFlow(false)
    val paymentProcessingMessage = MutableStateFlow("")
    
    // Receipt standard details
    val activeReceiptTransaction = MutableStateFlow<Transaction?>(null)

    // User's own VPA
    val myVpa = "amrita@upiflow"
    val myName = "Amrita Sen"

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
        transactions = repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Load or initialize wallet balance (defaults to ₹8000.0)
        val savedBalance = sharedPrefs.getFloat("wallet_balance", -1f)
        if (savedBalance < 0) {
            walletBalance.value = 8000.0
            sharedPrefs.edit().putFloat("wallet_balance", 8000.0f).apply()
        } else {
            walletBalance.value = savedBalance.toDouble()
        }
    }

    private fun updatePersistedBalance(newBalance: Double) {
        walletBalance.value = newBalance
        sharedPrefs.edit().putFloat("wallet_balance", newBalance.toFloat()).apply()
    }

    fun navigateTo(screen: PaymentScreen) {
        currentScreen.value = screen
    }

    fun resetSendForm() {
        sendTargetVpa.value = ""
        sendTargetName.value = ""
        sendAmountString.value = ""
        sendNote.value = ""
    }

    fun prefillSendForm(vpa: String, name: String, amount: Double?, note: String) {
        sendTargetVpa.value = vpa
        sendTargetName.value = name
        sendAmountString.value = amount?.toString() ?: ""
        sendNote.value = note
        navigateTo(PaymentScreen.SEND_MONEY)
    }

    // Parse scanned/pasted raw UPI URI
    fun handleScannedUpiLink(link: String): Boolean {
        if (!link.startsWith("upi://pay", ignoreCase = true)) return false
        try {
            val uri = android.net.Uri.parse(link)
            val pa = uri.getQueryParameter("pa") ?: ""
            val pn = uri.getQueryParameter("pn") ?: ""
            val am = uri.getQueryParameter("am")?.toDoubleOrNull()
            val tn = uri.getQueryParameter("tn") ?: ""
            if (pa.isNotEmpty()) {
                prefillSendForm(pa, pn, am, tn)
                return true
            }
        } catch (e: Exception) {
            // parsing error
        }
        return false
    }

    fun initiateSimulatedPayment(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val amt = sendAmountString.value.toDoubleOrNull()
        if (amt == null || amt <= 0) {
            onFailure("অনুগ্রহ করে একটি সঠিক পরিমাণ লিখুন।")
            return
        }
        if (amt > walletBalance.value) {
            onFailure("আপনার ওয়ালেটে পর্যাপ্ত টাকা নেই।")
            return
        }
        val targetVpa = sendTargetVpa.value.trim()
        if (targetVpa.isEmpty() || !targetVpa.contains("@")) {
            onFailure("অনুগ্রহ করে একটি সঠিক UPI আইডি লিখুন।")
            return
        }

        val targetName = sendTargetName.value.trim().ifEmpty { "UPI Payee" }
        val note = sendNote.value.trim().ifEmpty { "UPI ট্রান্সফার" }

        viewModelScope.launch {
            isProcessingPayment.value = true
            paymentProcessingMessage.value = "UPI সার্ভারের সাথে সংযোগ করা হচ্ছে..."
            delay(1200)

            paymentProcessingMessage.value = "সিকিউর পিন যাচাই করা হচ্ছে..."
            delay(1000)

            paymentProcessingMessage.value = "টাকা পাঠানো হচ্ছে..."
            delay(1000)

            val txnId = "TXN" + UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
            val transaction = Transaction(
                payeeName = targetName,
                payeeVpa = targetVpa,
                amount = amt,
                note = note,
                type = "DEBIT",
                status = "SUCCESS",
                txnRef = txnId
            )

            // Deduct from wallet and save
            val newBal = walletBalance.value - amt
            updatePersistedBalance(newBal)
            repository.insert(transaction)

            activeReceiptTransaction.value = transaction
            isProcessingPayment.value = false
            resetSendForm()
            navigateTo(PaymentScreen.RECEIPT)
            onSuccess()
        }
    }

    fun addFundsToWallet(
        amount: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isProcessingPayment.value = true
            paymentProcessingMessage.value = "পেমেন্ট গেটওয়ের সাথে সংযোগ করা হচ্ছে..."
            delay(1000)
            paymentProcessingMessage.value = "ওয়ালেটে টাকা যোগ করা হচ্ছে..."
            delay(800)

            val txnId = "DEP" + UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
            val transaction = Transaction(
                payeeName = "ওয়ালেট রিচার্জ (Self)",
                payeeVpa = myVpa,
                amount = amount,
                note = "নেটব্যাংকিং দ্বারা লোড",
                type = "CREDIT",
                status = "SUCCESS",
                txnRef = txnId
            )

            val newBal = walletBalance.value + amount
            updatePersistedBalance(newBal)
            repository.insert(transaction)

            activeReceiptTransaction.value = transaction
            isProcessingPayment.value = false
            navigateTo(PaymentScreen.RECEIPT)
            onSuccess()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            updatePersistedBalance(8000.0)
            activeReceiptTransaction.value = null
        }
    }
}
