package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.qarjyflow.data.local.dao.TransactionDao
import kz.qarjyflow.data.mapper.toDomain
import kz.qarjyflow.data.mapper.toEntity
import kz.qarjyflow.domain.model.Transaction

/** ViewModel тек осы интерфейсті біледі. Тестте оның орнына FakeTransactionRepository қойылады. */
interface TransactionRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    suspend fun add(transaction: Transaction)
    suspend fun addAll(transactions: List<Transaction>)
    suspend fun delete(id: Long)
    suspend fun clearAll()
}

class OfflineTransactionRepository(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    // Room-ның suspend функциялары өздері фондық ағында жұмыс істейді (main-safe)
    override suspend fun add(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }

    override suspend fun addAll(transactions: List<Transaction>) {
        dao.insertAll(transactions.map { it.toEntity() })
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun clearAll() {
        dao.deleteAll()
    }
}
