package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. DATABASE ENTITIES
// ==========================================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phone: String, // Main unique key used for login
    val fullName: String,
    val passwordHashed: String, // Encrypted password (AES-256 simulation hashes)
    val role: String, // "ADMIN", "AGENT", "CUSTOMER"
    val balance: Double = 50000.0, // Default initial virtual balance
    val profitBalance: Double = 0.0, // For agents or admin commission
    val status: String = "ACTIVE", // "ACTIVE", "SUSPENDED"
    val pinCode: String = "1234", // OTP / Security PIN
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val location: String,
    val balance: Double,
    val commissionPercent: Double = 1.5,
    val status: String = "ACTIVE", // "ACTIVE", "BLOCKED"
    val parentUserPhone: String // Who created this agent (Admin)
)

@Entity(tableName = "transfers")
data class TransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderPhone: String,
    val receiverPhone: String,
    val receiverName: String,
    val amount: Double,
    val fee: Double,
    val secretCode: String, // Unique transfer tracking reference
    val status: String = "PENDING", // "PENDING", "RECEIVED", "CANCELLED"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userPhone: String,
    val serviceName: String, // e.g., "يمن موبايل", "دفع فواتير الكهرباء", "إيداع"
    val type: String, // "RECHARGE", "BILL", "DEPOSIT", "WITHDRAW", "TRANSFER_SEND", "TRANSFER_RECEIVE", "COMMISSION"
    val packageName: String = "شحن مباشر",
    val amount: Double,
    val targetPhone: String = "",
    val referenceNumber: String,
    val status: String, // "SUCCESS", "PENDING", "FAILED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey val id: String, // e.g. "yemen_mobile", "sabafon", "you", "y", "electricity", "water", "internet", "fixed_line", "school_fees", "gov_fees"
    val name: String,
    val category: String, // "TELECOM", "PAYMENT", "GOVERNMENT"
    val commissionRate: Double = 2.0 // Configurable Admin commission fee %
)

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceId: String,
    val name: String,
    val price: Double,
    val description: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val type: String, // "SYSTEM", "PROMOTION", "SECURITY", "TRANSACTION"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val userPhone: String,
    val details: String,
    val ipAddress: String = "127.0.0.1",
    val success: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)


// ==========================================
// 2. DATA ACCESS OBJECTS (DAOs)
// ==========================================

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET balance = :newBalance WHERE phone = :phone")
    suspend fun updateBalance(phone: String, newBalance: Double)
}

@Dao
interface AgentDao {
    @Query("SELECT * FROM agents ORDER BY id DESC")
    fun getAllAgentsFlow(): Flow<List<AgentEntity>>

    @Query("SELECT * FROM agents WHERE phone = :phone LIMIT 1")
    suspend fun getAgentByPhone(phone: String): AgentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: AgentEntity)

    @Update
    suspend fun updateAgent(agent: AgentEntity)

    @Delete
    suspend fun deleteAgent(agent: AgentEntity)
}

@Dao
interface TransferDao {
    @Query("SELECT * FROM transfers ORDER BY createdAt DESC")
    fun getAllTransfersFlow(): Flow<List<TransferEntity>>

    @Query("SELECT * FROM transfers WHERE secretCode = :secretCode LIMIT 1")
    suspend fun getTransferBySecret(secretCode: String): TransferEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: TransferEntity)

    @Update
    suspend fun updateTransfer(transfer: TransferEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE userPhone = :userPhone ORDER BY timestamp DESC")
    fun getTransactionsByUserFlow(userPhone: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services")
    suspend fun getAllServices(): List<ServiceEntity>

    @Query("SELECT * FROM services")
    fun getAllServicesFlow(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Update
    suspend fun updateService(service: ServiceEntity)
}

@Dao
interface PackageDao {
    @Query("SELECT * FROM packages WHERE serviceId = :serviceId")
    suspend fun getPackagesForService(serviceId: String): List<PackageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackages(packages: List<PackageEntity>)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogsFlow(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)
}


// ==========================================
// 3. APP DATABASE
// ==========================================

@Database(
    entities = [
        UserEntity::class,
        AgentEntity::class,
        TransferEntity::class,
        TransactionEntity::class,
        ServiceEntity::class,
        PackageEntity::class,
        NotificationEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val userDao: UserDao
    abstract val agentDao: AgentDao
    abstract val transferDao: TransferDao
    abstract val transactionDao: TransactionDao
    abstract val serviceDao: ServiceDao
    abstract val packageDao: PackageDao
    abstract val notificationDao: NotificationDao
    abstract val auditLogDao: AuditLogDao
}
