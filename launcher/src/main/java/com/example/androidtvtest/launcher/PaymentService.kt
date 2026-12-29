package com.example.androidtvtest.launcher

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Process
import android.util.Log
import com.example.androidtvtest.IPaymentService

class PaymentService : Service() {
    private var purchased = false

    private val binder = object : IPaymentService.Stub() {
        @Synchronized
        override fun buy(productId: String?): String {
            enforceCallingPermission(
                "com.example.androidtvtest.permission.PAYMENT",
                "Payment permission required"
            )
            Log.d(
                "PaymentService",
                "Client UID=${Binder.getCallingUid()}, launcher UID=${Process.myUid()}"
            )

            if (productId != "premium") {
                return "Product not found"
            }

            if (purchased) {
                return "Already purchased"
            }

            purchased = true

            return "Payment successful"
        }
    }

    override fun onBind(intent: Intent): IBinder = binder
}
