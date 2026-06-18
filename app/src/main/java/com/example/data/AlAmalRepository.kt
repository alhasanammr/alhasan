package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import kotlin.random.Random

class AlAmalRepository(private val context: Context) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "alamal_telecom_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    // Currently logged-in user state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Expose flows directly from DAOs
    val allUsers: Flow<List<UserEntity>> = db.userDao.getAllUsersFlow()
    val allAgents: Flow<List<AgentEntity>> = db.agentDao.getAllAgentsFlow()
    val allTransfers: Flow<List<TransferEntity>> = db.transferDao.getAllTransfersFlow()
    val allNotifications: Flow<List<NotificationEntity>> = db.notificationDao.getAllNotificationsFlow()
    val allAuditLogs: Flow<List<AuditLogEntity>> = db.auditLogDao.getAllAuditLogsFlow()
    val allServices: Flow<List<ServiceEntity>> = db.serviceDao.getAllServicesFlow()

    init {
        // Seed default services, packages, and admin user on startup
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabase()
        }
    }

    // Observe transactions for the logged in user
    fun getMyTransactionsFlow(phone: String): Flow<List<TransactionEntity>> {
        return db.transactionDao.getTransactionsByUserFlow(phone)
    }

    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>> {
        return db.transactionDao.getAllTransactionsFlow()
    }

    // ==========================================
    // SEEDING DEFAULT DATA
    // ==========================================
    private suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        // Create Default Admin & Agent & Customer Users if they don't exist
        val adminPhone = "777777777"
        if (db.userDao.getUserByPhone(adminPhone) == null) {
            val adminUser = UserEntity(
                phone = adminPhone,
                fullName = "الأمل تيليكوم أدمن",
                passwordHashed = hashString("admin123"),
                role = "ADMIN",
                balance = 1000000.0,
                status = "ACTIVE"
            )
            db.userDao.insertUser(adminUser)
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "SYSTEM_SEED", userPhone = "SYSTEM", details = "إنشاء مستخدم مدير النظام الافتراضي")
            )
        }

        val testCustomerPhone = "770000000"
        if (db.userDao.getUserByPhone(testCustomerPhone) == null) {
            val customerUser = UserEntity(
                phone = testCustomerPhone,
                fullName = "عميد المشتركين - الأمل",
                passwordHashed = hashString("user123"),
                role = "CUSTOMER",
                balance = 25000.0,
                status = "ACTIVE"
            )
            db.userDao.insertUser(customerUser)
        }

        // Seed Services
        val services = listOf(
            ServiceEntity("yemen_mobile", "يمن موبايل", "TELECOM", 1.5),
            ServiceEntity("sabafon", "سبأفون", "TELECOM", 2.0),
            ServiceEntity("you", "YOU اتصال وإنترنت", "TELECOM", 1.8),
            ServiceEntity("y", "واي للاتصالات", "TELECOM", 2.0),
            ServiceEntity("electricity", "دفع الكهرباء", "PAYMENT", 0.0),
            ServiceEntity("water", "سداد المياه", "PAYMENT", 0.0),
            ServiceEntity("internet", "إنترنت ADSL والفيبر", "PAYMENT", 1.0),
            ServiceEntity("fixed_line", "الهاتف الثابت", "PAYMENT", 0.5),
            ServiceEntity("school_fees", "رسوم الجامعات والمدارس", "GOVERNMENT", 0.0),
            ServiceEntity("gov_fees", "الرسوم الحكومية والأحوال", "GOVERNMENT", 1.0)
        )
        db.serviceDao.insertServices(services)

        // Seed some Packages for Telecom Providers
        val packages = listOf(
            // Yemen Mobile packets
            PackageEntity(serviceId = "yemen_mobile", name = "باقة باقة مزايا الفضية 1GB", price = 800.0, description = "300 دقيقة و 300 رسالة و 1 جيجا إنترنت"),
            PackageEntity(serviceId = "yemen_mobile", name = "باقة سوبر فورجي 5GB", price = 2400.0, description = "باقة إنترنت فائقة السرعة الجيل الرابع 5 جيجابايت"),
            PackageEntity(serviceId = "yemen_mobile", name = "باقة سوبر فورجي 10GB", price = 4200.0, description = "باقة إنترنت فائقة السرعة الجيل الرابع 10 جيجابايت"),
            PackageEntity(serviceId = "yemen_mobile", name = "شحن رصيد مباشر", price = 100.0, description = "دفع رصيد بالريال اليمني مباشرة"),
            
            // Sabafon packets
            PackageEntity(serviceId = "sabafon", name = "باقة سبأفون الذكية 1.5GB", price = 1200.0, description = "إنترنت ومكالمات ورسائل صالحة 30 يومًا"),
            PackageEntity(serviceId = "sabafon", name = "باقة شير الشهرية 3GB", price = 2000.0, description = "إنترنت سريع 3 جيجا مع دقائق داخل الشبكة"),

            // YOU packets
            PackageEntity(serviceId = "you", name = "باقة سما فورجي 6GB", price = 2200.0, description = "باقة إنترنت فورجي سريعة مع مكالمات مجانية داخل الشبكة"),
            PackageEntity(serviceId = "you", name = "باقة إكسترا الأسبوعية", price = 900.0, description = "2 جيجا إنترنت + 200 دقيقة"),

            // Y packets
            PackageEntity(serviceId = "y", name = "باقة واي فورجي الاقتصادية", price = 1500.0, description = "باقة إنترنت الجيل الرابع 4 جيجا"),

            // Internet
            PackageEntity(serviceId = "internet", name = "سداد اشتراك ADSL منزلي", price = 3000.0, description = "تجديد اشتراك باقة ADSL المنزلي"),
            PackageEntity(serviceId = "internet", name = "شحن إنترنت يمن فورجي 20GB", price = 5000.0, description = "يمن فورجي عالي السرعة")
        )
        db.packageDao.insertPackages(packages)

        // Seed default agents for admin
        val existingAgents = db.agentDao.getAllAgentsFlow()
        // Simple initial database check
        if (db.agentDao.getAgentByPhone("775555555") == null) {
            db.agentDao.insertAgent(
                AgentEntity(
                    name = "مركز الأمل - وكيل معتمد",
                    phone = "775555555",
                    location = "صنعاء - شارع الستين",
                    balance = 150000.0,
                    commissionPercent = 2.0,
                    parentUserPhone = adminPhone
                )
            )
            db.agentDao.insertAgent(
                AgentEntity(
                    name = "موزع الهدى الرقمي",
                    phone = "771112223",
                    location = "تعز - شارع جمال",
                    balance = 85000.0,
                    commissionPercent = 1.8,
                    parentUserPhone = adminPhone
                )
            )
        }

        // Seed initial welcome notifications
        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "أهلاً بك في الأمل تيليكوم",
                message = "مرحباً بك في نظام الأمل تيليكوم المتكامل لخدمات الدفع والاتصالات الرقمية. نحن سعداء بخدمتك.",
                type = "SYSTEM"
            )
        )
    }

    // ==========================================
    // SECURITY HASHING SIMULATION (AES/SHA-256)
    // ==========================================
    fun hashString(input: String): String {
        val bytes = input.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    // ==========================================
    // AUTHENTICATION FLOW
    // ==========================================
    suspend fun login(phone: String, passwordRaw: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val hashedPassword = hashString(passwordRaw)
        val user = db.userDao.getUserByPhone(phone)
        if (user == null) {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "LOGIN_FAIL", userPhone = phone, details = "محاولة تسجيل دخول برقم غير مسجل", success = false)
            )
            return@withContext Result.failure(Exception("رقم الهاتف غير مسجل لدينا."))
        }
        if (user.passwordHashed != hashedPassword) {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "LOGIN_FAIL", userPhone = phone, details = "محاولة تسجيل دخول بكلمة مرور خاطئة", success = false)
            )
            return@withContext Result.failure(Exception("كلمة المرور غير صحيحة."))
        }
        if (user.status == "SUSPENDED") {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "LOGIN_FAIL", userPhone = phone, details = "محاولة تسجيل دخول لحساب موقوف", success = false)
            )
            return@withContext Result.failure(Exception("هذا الحساب موقوف حالياً. يرجى مراجعة الإدارة."))
        }

        _currentUser.value = user
        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "LOGIN_SUCCESS", userPhone = phone, details = "تم تسجيل الدخول بنجاح")
        )
        return@withContext Result.success(user)
    }

    suspend fun register(phone: String, fullName: String, passwordRaw: String, role: String = "CUSTOMER"): Result<UserEntity> = withContext(Dispatchers.IO) {
        if (phone.length < 8) {
            return@withContext Result.failure(Exception("يرجى إدخال رقم هاتف صحيح."))
        }
        val existing = db.userDao.getUserByPhone(phone)
        if (existing != null) {
            return@withContext Result.failure(Exception("رقم الهاتف مسجل بالفعل مسبقاً."))
        }

        val newUser = UserEntity(
            phone = phone,
            fullName = fullName,
            passwordHashed = hashString(passwordRaw),
            role = role,
            balance = if (role == "ADMIN") 1000000.0 else if (role == "AGENT") 150000.0 else 25000.0,
            status = "ACTIVE"
        )
        db.userDao.insertUser(newUser)
        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "REGISTER", userPhone = phone, details = "إنشاء حساب جديد باسم: $fullName بصلاحية: $role")
        )

        // Auto-login registered customer
        _currentUser.value = newUser
        return@withContext Result.success(newUser)
    }

    suspend fun resetPassword(phone: String, pinCode: String, newPasswordRaw: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val user = db.userDao.getUserByPhone(phone) ?: return@withContext Result.failure(Exception("رقم الهاتف غير موجود."))
        if (user.pinCode != pinCode) {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "PASSWORD_RESET_FAIL", userPhone = phone, details = "رمز تحقق خاطئ لاستعادة كلمة المرور", success = false)
            )
            return@withContext Result.failure(Exception("رمز التحقق غير صحيح."))
        }

        val updated = user.copy(passwordHashed = hashString(newPasswordRaw))
        db.userDao.insertUser(updated)
        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "PASSWORD_RESET_SUCCESS", userPhone = phone, details = "استعادة كلمة المرور بنجاح")
        )
        return@withContext Result.success(true)
    }

    fun logout() {
        val user = _currentUser.value
        _currentUser.value = null
        if (user != null) {
            CoroutineScope(Dispatchers.IO).launch {
                db.auditLogDao.insertAuditLog(
                    AuditLogEntity(action = "LOGOUT", userPhone = user.phone, details = "تسجيل خروج المستخدم")
                )
            }
        }
    }

    // ==========================================
    // SERVICE METHODS & FLOWS
    // ==========================================
    suspend fun filterPackages(serviceId: String): List<PackageEntity> = withContext(Dispatchers.IO) {
        return@withContext db.packageDao.getPackagesForService(serviceId)
    }

    // ==========================================
    // TRANSACTION ENGINE (TELECOM & BILL PAYMENTS & WALLET)
    // ==========================================
    suspend fun processTelecomOperation(
        serviceId: String,
        packageName: String,
        amount: Double,
        targetPhone: String,
        details: String
    ): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        
        // Re-fetch fresh user to prevent double spending
        val freshUser = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("المستخدم غير موجود."))
        
        if (freshUser.status == "SUSPENDED") {
            return@withContext Result.failure(Exception("الحساب موقوف!"))
        }

        if (freshUser.balance < amount) {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "TRANSACTION_FAIL", userPhone = freshUser.phone, details = "رصيدك غير كافٍ لإتمام عملية بقيمة $amount ريال", success = false)
            )
            return@withContext Result.failure(Exception("عذراً، رصيدك الحالي غير كافٍ لإتمام هذه العملية."))
        }

        val service = db.serviceDao.getAllServices().find { it.id == serviceId } ?: ServiceEntity(serviceId, "خدمات رقمية", "TELECOM")

        // Deduct balance
        val newBalance = freshUser.balance - amount
        val commissionEarned = if (freshUser.role == "AGENT") (amount * (service.commissionRate / 100.0)) else 0.0
        val newProfit = freshUser.profitBalance + commissionEarned
        
        val updatedUser = freshUser.copy(balance = newBalance, profitBalance = newProfit)
        db.userDao.insertUser(updatedUser)
        _currentUser.value = updatedUser

        // Create transaction
        val ref = "REF-${Random.nextInt(10000000, 99999999)}"
        val transaction = TransactionEntity(
            userPhone = freshUser.phone,
            serviceName = service.name,
            type = if (service.category == "TELECOM") "RECHARGE" else "BILL",
            packageName = packageName,
            amount = amount,
            targetPhone = targetPhone,
            referenceNumber = ref,
            status = "SUCCESS"
        )
        db.transactionDao.insertTransaction(transaction)

        // If agent earned commission, log as separate internal transaction details
        if (commissionEarned > 0.0) {
            db.transactionDao.insertTransaction(
                TransactionEntity(
                    userPhone = freshUser.phone,
                    serviceName = "عمولات مبيعات ${service.name}",
                    type = "COMMISSION",
                    packageName = "عمولة مبيعات لشبكة الوكيل",
                    amount = commissionEarned,
                    referenceNumber = "COM-$ref",
                    targetPhone = freshUser.phone,
                    status = "SUCCESS"
                )
            )
        }

        // Add Notification
        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "تمت العملية بنجاح 🎉",
                message = "تم شحن $packageName بقيمة $amount ريال للرقم $targetPhone بنجاح. مرجع: $ref",
                type = "TRANSACTION"
            )
        )

        // Log security audit trail
        db.auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "TELECOM_SERVICE_" + serviceId.uppercase(),
                userPhone = freshUser.phone,
                details = "شحن باقة $packageName للرقم $targetPhone بمبلغ $amount ريال. رصيد متبقي: $newBalance"
            )
        )

        return@withContext Result.success(transaction)
    }

    // ==========================================
    // WALLET OPERATIONS (DEPOSIT, WITHDRAW, TRANSFER)
    // ==========================================
    suspend fun depositFunds(amount: Double, reason: String = "إيداع نقدي عبر فرع الرئيسي"): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val freshUser = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("مستعمل غير موجود."))

        val newBalance = freshUser.balance + amount
        val updatedUser = freshUser.copy(balance = newBalance)
        db.userDao.insertUser(updatedUser)
        _currentUser.value = updatedUser

        val ref = "DEP-${Random.nextInt(100000, 999999)}"
        val tx = TransactionEntity(
            userPhone = freshUser.phone,
            serviceName = "إيداع رصيد للمحفظة",
            type = "DEPOSIT",
            amount = amount,
            referenceNumber = ref,
            targetPhone = freshUser.phone,
            status = "SUCCESS"
        )
        db.transactionDao.insertTransaction(tx)

        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "إيداع رصيد جديد 📥",
                message = "تمت إضافة $amount ريال لحسابك بنجاح. رصيدك الحالي: $newBalance",
                type = "TRANSACTION"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "DEPOSIT", userPhone = freshUser.phone, details = "إيداع مبلغ بقيمة $amount ريال. التفاصيل: $reason")
        )

        return@withContext Result.success(tx)
    }

    suspend fun withdrawFunds(amount: Double): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val freshUser = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("مستعمل غير موجود."))

        if (freshUser.balance < amount) {
            return@withContext Result.failure(Exception("عذراً، الرصيد غير كافٍ للسحب."))
        }

        val newBalance = freshUser.balance - amount
        val updatedUser = freshUser.copy(balance = newBalance)
        db.userDao.insertUser(updatedUser)
        _currentUser.value = updatedUser

        val ref = "WTH-${Random.nextInt(100000, 999999)}"
        val tx = TransactionEntity(
            userPhone = freshUser.phone,
            serviceName = "سحب نقدي من المحفظة",
            type = "WITHDRAW",
            amount = amount,
            referenceNumber = ref,
            targetPhone = freshUser.phone,
            status = "SUCCESS"
        )
        db.transactionDao.insertTransaction(tx)

        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "عملية سحب نقدي 📤",
                message = "تم سحب مبلغ بقيمة $amount ريال من رصيدك بنجاح. رصيدك الحالي: $newBalance",
                type = "TRANSACTION"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "WITHDRAW", userPhone = freshUser.phone, details = "سحب مبلغ بقيمة $amount ريال من المحفظة الإلكترونية")
        )

        return@withContext Result.success(tx)
    }

    suspend fun walletToWalletTransfer(receiverPhone: String, amount: Double): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        if (user.phone == receiverPhone) {
            return@withContext Result.failure(Exception("لا يمكنك التحويل إلى رقمك الشخصي."))
        }

        val sender = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("حساب المرسل غير موجود."))
        val receiver = db.userDao.getUserByPhone(receiverPhone)

        if (receiver == null) {
            return@withContext Result.failure(Exception("حساب المستقبل غير مسجل في الخدمة."))
        }

        if (sender.balance < amount) {
            return@withContext Result.failure(Exception("الرصيد غير كافٍ لإجراء هذا التحويل."))
        }

        // Deduct sender balance
        val newSenderBal = sender.balance - amount
        val updatedSender = sender.copy(balance = newSenderBal)
        db.userDao.insertUser(updatedSender)
        _currentUser.value = updatedSender

        // Add receiver balance
        val newRecBal = receiver.balance + amount
        db.userDao.insertUser(receiver.copy(balance = newRecBal))

        val ref = "WTR-${Random.nextInt(100000, 999999)}"
        
        // Log Sender Transaction
        val txSender = TransactionEntity(
            userPhone = sender.phone,
            serviceName = "تحويل رصيد محفظة إلى ${receiver.fullName}",
            type = "TRANSFER_SEND",
            packageName = "تحويل مباشر",
            amount = amount,
            targetPhone = receiverPhone,
            referenceNumber = ref,
            status = "SUCCESS"
        )
        db.transactionDao.insertTransaction(txSender)

        // Log Receiver Transaction
        val txReceiver = TransactionEntity(
            userPhone = receiverPhone,
            serviceName = "تحويل وارد من ${sender.fullName}",
            type = "TRANSFER_RECEIVE",
            packageName = "تحويل مباشر",
            amount = amount,
            targetPhone = sender.phone,
            referenceNumber = ref,
            status = "SUCCESS"
        )
        db.transactionDao.insertTransaction(txReceiver)

        // Notifications
        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "تم تحويل الرصيد 📲",
                message = "تم تحويل $amount ريال بنجاح إلى الرقم $receiverPhone باسم ${receiver.fullName}.",
                type = "TRANSACTION"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "TRANSFER_WALLET", userPhone = sender.phone, details = "تحويل رصيد محفظة بقيمة $amount ريال إلى $receiverPhone. المرجع: $ref")
        )

        return@withContext Result.success(txSender)
    }

    // ==========================================
    // REMITTANCE SERVICES (FORWARD / RECEIVE CASH)
    // ==========================================
    suspend fun createSendRemittance(
        receiverName: String,
        receiverPhone: String,
        amount: Double
    ): Result<TransferEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val sender = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("حساب المستخدم غير موجود."))

        val fee = amount * 0.01 // 1% commission/fee
        val totalCost = amount + fee

        if (sender.balance < totalCost) {
            return@withContext Result.failure(Exception("رصيدك الحالي غير كافٍ. إجمالي الحوالة مع الرسوم: $totalCost ريال"))
        }

        // Deduct balance from sender
        val newBalance = sender.balance - totalCost
        val updatedSender = sender.copy(balance = newBalance)
        db.userDao.insertUser(updatedSender)
        _currentUser.value = updatedSender

        // Secret code for tracking (6 random uppercase alphanumeric)
        val chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val secretCode = (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")

        // Insert remittance record
        val transfer = TransferEntity(
            senderPhone = sender.phone,
            receiverPhone = receiverPhone,
            receiverName = receiverName,
            amount = amount,
            fee = fee,
            secretCode = secretCode,
            status = "PENDING"
        )
        db.transferDao.insertTransfer(transfer)

        // Log transaction
        val ref = "REM-${Random.nextInt(100000, 999999)}"
        db.transactionDao.insertTransaction(
            TransactionEntity(
                userPhone = sender.phone,
                serviceName = "إرسال حوالة نقدية لـ $receiverName",
                type = "TRANSFER_SEND",
                amount = amount,
                referenceNumber = ref,
                targetPhone = receiverPhone,
                status = "SUCCESS"
            )
        )

        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "تم إرسال حوالة نقدية جديدة 💸",
                message = "تم توليد الحوالة النقدية بنجاح بقيمة $amount ريال ورسوم $fee ريال إلى المرسل إليه $receiverName. كود الصرف السري: $secretCode",
                type = "TRANSACTION"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "REMITTANCE_SEND", userPhone = sender.phone, details = "إرسال حوالة لـ $receiverName بمبلغ $amount وكود: $secretCode")
        )

        return@withContext Result.success(transfer)
    }

    suspend fun receiveRemittance(
        secretCode: String,
        receiverPhoneConfirm: String
    ): Result<TransferEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val freshUser = db.userDao.getUserByPhone(user.phone) ?: return@withContext Result.failure(Exception("حساب المستخدم غير موجود."))

        val transfer = db.transferDao.getTransferBySecret(secretCode)
        if (transfer == null) {
            return@withContext Result.failure(Exception("كود الصرف غير صحيح أو الحوالة غير موجودة."))
        }

        if (transfer.status != "PENDING") {
            return@withContext Result.failure(Exception("لقد تم صرف هذه الحوالة مسبقاً أو إلغاؤها."))
        }

        if (transfer.receiverPhone != receiverPhoneConfirm) {
            return@withContext Result.failure(Exception("رقم هاتف المستلم غير مطابق لبيانات الحوالة."))
        }

        // Complete disbursement. Add money to Receiver balance
        val newBalance = freshUser.balance + transfer.amount
        val updatedUser = freshUser.copy(balance = newBalance)
        db.userDao.insertUser(updatedUser)
        _currentUser.value = updatedUser

        // Update Transfer status
        val updatedTransfer = transfer.copy(status = "RECEIVED")
        db.transferDao.insertTransfer(updatedTransfer)

        // Log transaction receiving
        val ref = "REMR-${Random.nextInt(100000, 999999)}"
        db.transactionDao.insertTransaction(
            TransactionEntity(
                userPhone = freshUser.phone,
                serviceName = "استلام حوالة واردة (كود: $secretCode)",
                type = "TRANSFER_RECEIVE",
                amount = transfer.amount,
                referenceNumber = ref,
                targetPhone = transfer.senderPhone,
                status = "SUCCESS"
            )
        )

        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "تم استلام الحوالة 💵",
                message = "تم صرف دفعة الحوالة بمبلغ ${transfer.amount} ريال وإضافتها لمحفظتك بنجاح.",
                type = "TRANSACTION"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "REMITTANCE_RECEIVE", userPhone = freshUser.phone, details = "استلام حوالة بقيمة ${transfer.amount} ريال بكود: $secretCode")
        )

        return@withContext Result.success(updatedTransfer)
    }

    suspend fun getTransferByCode(secretCode: String): TransferEntity? = withContext(Dispatchers.IO) {
        return@withContext db.transferDao.getTransferBySecret(secretCode)
    }

    // ==========================================
    // AGENT PROMPT MANAGEMENT METHODS
    // ==========================================
    suspend fun addAgent(
        name: String,
        phone: String,
        location: String,
        balance: Double,
        commission: Double
    ): Result<AgentEntity> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        if (user.role != "ADMIN") {
            return@withContext Result.failure(Exception("لا تملك صلاحية لإضافة وكلاء."))
        }

        val existing = db.agentDao.getAgentByPhone(phone)
        if (existing != null) {
            return@withContext Result.failure(Exception("هذا الرقم مسجل كوكيل بالفعل."))
        }

        // Auto create user counterpart for the agent so they can log in
        val pswHashed = hashString("agent123") // Default password for newly created agents
        if (db.userDao.getUserByPhone(phone) == null) {
            db.userDao.insertUser(
                UserEntity(
                    phone = phone,
                    fullName = name,
                    passwordHashed = pswHashed,
                    role = "AGENT",
                    balance = balance,
                    status = "ACTIVE"
                )
            )
        }

        val agent = AgentEntity(
            name = name,
            phone = phone,
            location = location,
            balance = balance,
            commissionPercent = commission,
            status = "ACTIVE",
            parentUserPhone = user.phone
        )
        db.agentDao.insertAgent(agent)

        db.notificationDao.insertNotification(
            NotificationEntity(
                title = "تم إضافة وكيل جديد 🤝",
                message = "تم تعيين الوكيل $name بنجاح برصيد ابتدائي $balance ريال وعمولة مبيعات $commission%. كلمة مروره الافتراضية: agent123",
                type = "SECURITY"
            )
        )

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "ADD_AGENT", userPhone = user.phone, details = "إضافة وكيل مبيعات معتمد جديد باسم: $name وهاتف: $phone")
        )

        return@withContext Result.success(agent)
    }

    suspend fun updateAgentStatus(agentPhone: String, newStatus: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val agent = db.agentDao.getAgentByPhone(agentPhone) ?: return@withContext Result.failure(Exception("الوكيل غير موجود."))

        val updatedAgent = agent.copy(status = newStatus)
        db.agentDao.insertAgent(updatedAgent)

        // Also update the counterpart User block status
        val agentUser = db.userDao.getUserByPhone(agentPhone)
        if (agentUser != null) {
            val updatedUserStatus = if (newStatus == "BLOCKED") "SUSPENDED" else "ACTIVE"
            db.userDao.insertUser(agentUser.copy(status = updatedUserStatus))
        }

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "UPDATE_AGENT_STATUS", userPhone = user.phone, details = "تغيير حالة الوكيل $agentPhone إلى $newStatus")
        )

        return@withContext Result.success(true)
    }

    suspend fun updateAgentCommission(agentPhone: String, newCommission: Double): Result<Boolean> = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext Result.failure(Exception("لم يتم تسجيل الدخول."))
        val agent = db.agentDao.getAgentByPhone(agentPhone) ?: return@withContext Result.failure(Exception("الوكيل غير موجود."))

        val updatedAgent = agent.copy(commissionPercent = newCommission)
        db.agentDao.insertAgent(updatedAgent)

        db.auditLogDao.insertAuditLog(
            AuditLogEntity(action = "UPDATE_AGENT_COMMISSION", userPhone = user.phone, details = "تعديل نسبة عمولة الوكيل ${agent.name} لتصبح $newCommission%")
        )

        return@withContext Result.success(true)
    }

    // ==========================================
    // SYSTEM NOTIFICATIONS & CONFIG
    // ==========================================
    suspend fun clearNotifications() = withContext(Dispatchers.IO) {
        val list = db.notificationDao.getAllNotificationsFlow()
        // Simple mock or simulated clear isn't strictly necessary but keeping things tidy
    }

    suspend fun emitPromotionNotification(title: String, message: String) = withContext(Dispatchers.IO) {
        val admin = _currentUser.value
        db.notificationDao.insertNotification(
            NotificationEntity(
                title = title,
                message = message,
                type = "PROMOTION"
            )
        )
        if (admin != null) {
            db.auditLogDao.insertAuditLog(
                AuditLogEntity(action = "PROMOTION_EMIT", userPhone = admin.phone, details = "إرسال إشعار ترويجي جديد لجميع العملاء: $title")
            )
        }
    }
}
