package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AlAmalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AlAmalRepository(application)

    // Current screen navigation state
    private val _currentScreen = MutableStateFlow("SPLASH")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Navigation back stack to support deep nested flows
    private val screenHistory = mutableListOf<String>()

    // Current Logged-in User
    val currentUser: StateFlow<UserEntity?> = repository.currentUser

    // Observe Lists Reactively using flows
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAgents: StateFlow<List<AgentEntity>> = repository.allAgents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransfers: StateFlow<List<TransferEntity>> = repository.allTransfers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServices: StateFlow<List<ServiceEntity>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe current user's personal operations
    private val _myTransactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val myTransactions: StateFlow<List<TransactionEntity>> = _myTransactions.asStateFlow()

    private val _allTransactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val allTransactions: StateFlow<List<TransactionEntity>> = _allTransactions.asStateFlow()

    // ==========================================
    // UI INPUT FORMS STATES
    // ==========================================

    // Login Form State
    val loginPhone = MutableStateFlow("")
    val loginPassword = MutableStateFlow("")

    // Register Form State
    val regPhone = MutableStateFlow("")
    val regFullName = MutableStateFlow("")
    val regPassword = MutableStateFlow("")
    val regRole = MutableStateFlow("CUSTOMER") // CUSTOMER, AGENT, ADMIN

    // Password Recovery Form State
    val resetPhone = MutableStateFlow("")
    val resetPin = MutableStateFlow("")
    val resetNewPassword = MutableStateFlow("")

    // Selected Telecom / Payment service state
    private val _selectedService = MutableStateFlow<ServiceEntity?>(null)
    val selectedService: StateFlow<ServiceEntity?> = _selectedService.asStateFlow()

    private val _selectedServicePackages = MutableStateFlow<List<PackageEntity>>(emptyList())
    val selectedServicePackages: StateFlow<List<PackageEntity>> = _selectedServicePackages.asStateFlow()

    // Service Top-up / Bills Inputs
    val serviceTargetNumber = MutableStateFlow("")
    val serviceAmountText = MutableStateFlow("")
    val selectedPackage = MutableStateFlow<PackageEntity?>(null)

    // Wallet Inputs
    val walletOperationType = MutableStateFlow("DEPOSIT") // DEPOSIT, WITHDRAW, TRANSFER
    val walletAmountText = MutableStateFlow("")
    val walletTransferReceiverPhone = MutableStateFlow("")

    // Remittance Cash Transfer Inputs
    val remReceiverName = MutableStateFlow("")
    val remReceiverPhone = MutableStateFlow("")
    val remAmountText = MutableStateFlow("")
    val remSecretFilter = MutableStateFlow("")
    val remDisbursePhoneVerify = MutableStateFlow("")

    // Agent Management Inputs
    val agentName = MutableStateFlow("")
    val agentPhoneInput = MutableStateFlow("")
    val agentLocation = MutableStateFlow("")
    val agentBalanceInput = MutableStateFlow("")
    val agentCommissionInput = MutableStateFlow("")

    // Administrative Push Alerts
    val promoTitle = MutableStateFlow("")
    val promoMessage = MutableStateFlow("")

    // Status Feedback Message
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        // Collect logged in user transactions dynamically
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    repository.getMyTransactionsFlow(user.phone).collect { list ->
                        _myTransactions.value = list
                    }
                } else {
                    _myTransactions.value = emptyList()
                }
            }
        }

        viewModelScope.launch {
            repository.getAllTransactionsFlow().collect { list ->
                _allTransactions.value = list
            }
        }
    }

    // ==========================================
    // ACTIONS & SUBMISSIONS
    // ==========================================

    fun navigateTo(screen: String) {
        if (_currentScreen.value != "SPLASH") {
            screenHistory.add(_currentScreen.value)
        }
        _currentScreen.value = screen
        _statusMessage.value = null
        _errorMessage.value = null
    }

    fun goBack() {
        if (screenHistory.isNotEmpty()) {
            val previous = screenHistory.removeAt(screenHistory.lastIndex)
            _currentScreen.value = previous
        } else {
            _currentScreen.value = "MAIN"
        }
    }

    fun clearFeedback() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    // AUTHENTICATION
    fun executeLogin() {
        viewModelScope.launch {
            clearFeedback()
            val phone = loginPhone.value.trim()
            val pass = loginPassword.value.trim()

            if (phone.isEmpty() || pass.isEmpty()) {
                _errorMessage.value = "يرجى تعبئة جيع الحقول المطلوبة."
                return@launch
            }

            repository.login(phone, pass)
                .onSuccess {
                    clearLoginForm()
                    navigateTo("MAIN")
                }
                .onFailure {
                    _errorMessage.value = it.message
                }
        }
    }

    fun executeRegister() {
        viewModelScope.launch {
            clearFeedback()
            val phone = regPhone.value.trim()
            val name = regFullName.value.trim()
            val pass = regPassword.value.trim()
            val role = regRole.value

            if (phone.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                _errorMessage.value = "يرجى تعبئة جميع الحقول للتسجيل."
                return@launch
            }

            repository.register(phone, name, pass, role)
                .onSuccess {
                    clearRegisterForm()
                    navigateTo("MAIN")
                }
                .onFailure {
                    _errorMessage.value = it.message
                }
        }
    }

    fun executeResetPassword() {
        viewModelScope.launch {
            clearFeedback()
            val phone = resetPhone.value.trim()
            val pin = resetPin.value.trim()
            val newPass = resetNewPassword.value.trim()

            if (phone.isEmpty() || pin.isEmpty() || newPass.isEmpty()) {
                _errorMessage.value = "يرجى تعبئة جميع معلومات الأمان."
                return@launch
            }

            repository.resetPassword(phone, pin, newPass)
                .onSuccess {
                    _statusMessage.value = "تمت استعادة كلمة المرور بنجاح. تذكرها جيداً."
                    resetPhone.value = ""
                    resetPin.value = ""
                    resetNewPassword.value = ""
                    // Pop back to login screen in 2 seconds or let user transit
                }
                .onFailure {
                    _errorMessage.value = it.message
                }
        }
    }

    fun executeLogout() {
        repository.logout()
        loginPassword.value = ""
        navigateTo("LOGIN")
    }

    // SELECT SERVICE (e.g. Yemen Mobile, YOU...)
    fun selectService(service: ServiceEntity) {
        _selectedService.value = service
        viewModelScope.launch {
            _selectedServicePackages.value = repository.filterPackages(service.id)
            selectedPackage.value = null
            serviceTargetNumber.value = ""
            serviceAmountText.value = ""
            navigateTo("SERVICE_SCREEN")
        }
    }

    // PROCESS TELECOM OR BILL RECHARGE
    fun submitServiceOperation() {
        viewModelScope.launch {
            clearFeedback()
            val service = _selectedService.value ?: return@launch
            val target = serviceTargetNumber.value.trim()
            val amountText = serviceAmountText.value.trim()
            val pkg = selectedPackage.value

            // Either package is chosen containing its price, or a manual amount is entered
            val amount = pkg?.price ?: amountText.toDoubleOrNull() ?: 0.0
            val pkgName = pkg?.name ?: "شحن فوري رصيد"

            if (target.isEmpty()) {
                _errorMessage.value = "يرجى كتابة رقم الهاتف للخدمة."
                return@launch
            }

            if (amount <= 0.0) {
                _errorMessage.value = "يرجى إدخال قيمة صحيحة للشحن."
                return@launch
            }

            repository.processTelecomOperation(
                serviceId = service.id,
                packageName = pkgName,
                amount = amount,
                targetPhone = target,
                details = "شحن عبر تطبيق الأمل"
            ).onSuccess {
                _statusMessage.value = "تم تنفيذ العملية بنجاح! رقم المرجع: ${it.referenceNumber}"
                serviceTargetNumber.value = ""
                serviceAmountText.value = ""
                selectedPackage.value = null
            }.onFailure {
                _errorMessage.value = it.message
            }
        }
    }

    // PROCESS WALLET DEPOSIT/WITHDRAW/TRANSFER
    fun submitWalletOperation() {
        viewModelScope.launch {
            clearFeedback()
            val amount = walletAmountText.value.toDoubleOrNull() ?: 0.0
            if (amount <= 0.0) {
                _errorMessage.value = "يرجى كتابة مبلغ صحيح أكبر من صفر."
                return@launch
            }

            when (walletOperationType.value) {
                "DEPOSIT" -> {
                    repository.depositFunds(amount)
                        .onSuccess {
                            _statusMessage.value = "تم إيداع الرصيد بنجاح! تمت إضافة $amount ريال إلى محفظتك."
                            walletAmountText.value = ""
                        }
                        .onFailure { _errorMessage.value = it.message }
                }
                "WITHDRAW" -> {
                    repository.withdrawFunds(amount)
                        .onSuccess {
                            _statusMessage.value = "تمت عملية السحب بنجاح! الرصيد المتبقي بمحفظتك تم تحديثه."
                            walletAmountText.value = ""
                        }
                        .onFailure { _errorMessage.value = it.message }
                }
                "TRANSFER" -> {
                    val target = walletTransferReceiverPhone.value.trim()
                    if (target.isEmpty()) {
                        _errorMessage.value = "يرجى كتابة رقم هاتف المحفظة المستقبلة."
                        return@launch
                    }
                    repository.walletToWalletTransfer(target, amount)
                        .onSuccess {
                            _statusMessage.value = "تم التحويل بنجاح للرقم $target بقيمة $amount ريال."
                            walletAmountText.value = ""
                            walletTransferReceiverPhone.value = ""
                        }
                        .onFailure { _errorMessage.value = it.message }
                }
            }
        }
    }

    // REMITTANCE ACTIONS
    fun submitSendRemittance() {
        viewModelScope.launch {
            clearFeedback()
            val name = remReceiverName.value.trim()
            val phone = remReceiverPhone.value.trim()
            val amount = remAmountText.value.toDoubleOrNull() ?: 0.0

            if (name.isEmpty() || phone.isEmpty() || amount <= 0.0) {
                _errorMessage.value = "يرجى إدخال اسم المستلم الثلاثي ورقم الهاتف والمبلغ."
                return@launch
            }

            repository.createSendRemittance(name, phone, amount)
                .onSuccess {
                    _statusMessage.value = "أرسلت الحوالة بنجاح! كود الحوالة السري: ${it.secretCode}. والرسوم: ${it.fee} ريال."
                    remReceiverName.value = ""
                    remReceiverPhone.value = ""
                    remAmountText.value = ""
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    fun submitReceiveRemittance() {
        viewModelScope.launch {
            clearFeedback()
            val code = remSecretFilter.value.trim().uppercase()
            val phone = remDisbursePhoneVerify.value.trim()

            if (code.isEmpty() || phone.isEmpty()) {
                _errorMessage.value = "يرجى إدخال كود الحوالة ورقم المستلم لتأكيد الهوية."
                return@launch
            }

            repository.receiveRemittance(code, phone)
                .onSuccess {
                    _statusMessage.value = "مبارك! تم صرف الحوالة بنجاح بقيمة ${it.amount} ريال وإضافتها لمحفظتك."
                    remSecretFilter.value = ""
                    remDisbursePhoneVerify.value = ""
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    // ADMIN: AGENT MGMT
    fun submitAddAgent() {
        viewModelScope.launch {
            clearFeedback()
            val name = agentName.value.trim()
            val phone = agentPhoneInput.value.trim()
            val loc = agentLocation.value.trim()
            val bal = agentBalanceInput.value.toDoubleOrNull() ?: 0.0
            val comm = agentCommissionInput.value.toDoubleOrNull() ?: 1.5

            if (name.isEmpty() || phone.isEmpty() || loc.isEmpty() || bal <= 0.0) {
                _errorMessage.value = "يرجى إكمال بيانات الوكيل كاملة والرصيد الأولي."
                return@launch
            }

            repository.addAgent(name, phone, loc, bal, comm)
                .onSuccess {
                    _statusMessage.value = "تمت إضافة الوكيل ${it.name} بنجاح!"
                    agentName.value = ""
                    agentPhoneInput.value = ""
                    agentLocation.value = ""
                    agentBalanceInput.value = ""
                    agentCommissionInput.value = ""
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    fun toggleAgentStatus(phone: String, currentStatus: String) {
        viewModelScope.launch {
            clearFeedback()
            val newStatus = if (currentStatus == "ACTIVE") "BLOCKED" else "ACTIVE"
            repository.updateAgentStatus(phone, newStatus)
                .onSuccess {
                    _statusMessage.value = "تم تعديل حالة الوكيل بنجاح إلى $newStatus."
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    fun adjustAgentCommission(phone: String, comm: Double) {
        viewModelScope.launch {
            clearFeedback()
            repository.updateAgentCommission(phone, comm)
                .onSuccess { _statusMessage.value = "تم تعديل عمولة الوكيل لتصبح $comm%." }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    // ADMIN: BROADCAST ALERTS
    fun broadcastPromoAlert() {
        viewModelScope.launch {
            clearFeedback()
            val title = promoTitle.value.trim()
            val msg = promoMessage.value.trim()

            if (title.isEmpty() || msg.isEmpty()) {
                _errorMessage.value = "يرجى كتابة عنوان وتفاصيل الإعلان الترويجي."
                return@launch
            }

            repository.emitPromotionNotification(title, msg)
            _statusMessage.value = "تم بث الإعلان الترويجي فوراً لجميع الوكلاء والمستخدمين بنجاح."
            promoTitle.value = ""
            promoMessage.value = ""
        }
    }

    // CLEAR CORES
    private fun clearLoginForm() {
        loginPhone.value = ""
        loginPassword.value = ""
    }

    private fun clearRegisterForm() {
        regPhone.value = ""
        regFullName.value = ""
        regPassword.value = ""
    }
}
