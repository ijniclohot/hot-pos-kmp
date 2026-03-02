package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.entities.OrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert
    suspend fun insert(order: OrderEntity): Long

    @Update
    suspend fun update(order: OrderEntity)

    @Delete
    suspend fun delete(order: OrderEntity)

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Long): OrderEntity?

    @Query("SELECT * FROM orders WHERE orderNumber = :orderNumber LIMIT 1")
    suspend fun getOrderByNumber(orderNumber: String): OrderEntity?

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderStatus = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: String): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders WHERE date(createdAt / 1000, 'unixepoch') = date('now')")
    fun getTodayOrderCount(): Flow<Int>

    @Query("SELECT SUM(totalAmount) FROM orders WHERE date(createdAt / 1000, 'unixepoch') = date('now')")
    fun getTodayTotalSales(): Flow<Double?>

    @Query("SELECT * FROM orders WHERE strftime('%Y-%m-%d', createdAt / 1000, 'unixepoch') = :date ORDER BY createdAt DESC")
    fun getOrdersByDate(date: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE createdAt >= :startMillis AND createdAt <= :endMillis ORDER BY createdAt DESC")
    fun getOrdersByDateRange(startMillis: Long, endMillis: Long): Flow<List<OrderEntity>>
}

