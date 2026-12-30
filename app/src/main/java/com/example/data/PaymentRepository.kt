package com.example.data

import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {
    val allPayments: Flow<List<PaymentEntity>> = paymentDao.getAllPayments()

    suspend fun insert(payment: PaymentEntity): Long {
        return paymentDao.insertPayment(payment)
    }

    suspend fun deleteById(id: Long) {
        paymentDao.deletePaymentById(id)
    }

    suspend fun deleteAll() {
        paymentDao.deleteAllPayments()
    }
}
