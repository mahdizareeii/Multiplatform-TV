package com.example.androidtvtest

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

class PaymentService: Service() {
    private var purchased = false

    private val binder = object : IPaymentService.Stub() {
        @Synchronized
        override fun buy(productId: String?): String? {

            if (productId != "premium") {
                return "Product not found"
            }

            if (purchased) {
                return "Already purchased"
            }

            //api call and payment and get result
            purchased = true

            return "Payment successful"
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }
}