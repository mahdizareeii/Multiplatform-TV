package com.example.androidtvtest

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.RemoteException
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.example.androidtvtest.ui.theme.AndroidTvTestTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val LAUNCHER_PACKAGE = "com.example.androidtvtest.launcher"

/*
 * ========================================================================
 *                 ANDROID TV - IN APP PAYMENT ARCHITECTURE
 * ========================================================================
 *    Demo: :app and :launcher share IPaymentService.aidl.
 *    Android checks the signature permission when :app binds.
 *    The backend below is illustrative. The demo stores the purchase
 *    in PaymentService for the current session.
 *
 *    CLIENT APPLICATION          LAUNCHER APPLICATION          BACKEND
 *    Main Process                Background Service            Remote Server
 *
 *    +------------------+        +---------------------+      +-----------+
 *    |   MainActivity   |        |   PaymentService    |      |   API     |
 *    |                  |        |                     |      |           |
 *    |   Compose UI     |        |   Business Logic    |      | Database  |
 *    |   Buy Button     |        |   Authentication    |      | Payment   |
 *    |                  |        |   API Client        |      | Gateway   |
 *    +------------------+        +---------------------+      +-----------+
 *             |                            |                       |
 *             |       AIDL / Binder        |       HTTPS / REST    |
 *             | <------------------------> | <-------------------> |
 *             |                            |                       |
 *
 * ========================================================================
 *  1. CONNECT TO LAUNCHER
 * ========================================================================
 *
 *    MainActivity                 PaymentService
 *         |                            |
 *         |------ bindService() ------>|
 *         |                            |
 *         |                         onBind()
 *         |                            |
 *         |<-------- IBinder ----------|
 *         |                            |
 *    onServiceConnected()              |
 *         |                            |
 *    IPaymentService.Stub              |
 *         .asInterface(service)        |
 *         |                            |
 *    Proxy Ready                       |
 *
 * ========================================================================
 *  2. PAYMENT REQUEST
 * ========================================================================
 *
 *    CLIENT APP                   LAUNCHER                     BACKEND
 *         |                           |                           |
 *    User clicks Buy                  |                           |
 *         |                           |                           |
 *    buy("premium")                   |                           |
 *         |                           |                           |
 *    IPaymentService.Proxy            |                           |
 *         |                           |                           |
 *         |------ Binder IPC -------->|                           |
 *         |                           |                           |
 *         |                  IPaymentService.Stub                 |
 *         |                           |                           |
 *         |                     onTransact()                      |
 *         |                           |                           |
 *         |                     buy("premium")                    |
 *         |                           |                           |
 *         |                     API Client                        |
 *         |                           |                           |
 *         |                           |---- POST /payments ------>|
 *         |                           |                           |
 *         |                           |                   Validate User
 *         |                           |                   Check Product
 *         |                           |                   Process Payment
 *         |                           |                   Save Transaction
 *         |                           |                           |
 *         |                           |<----- API Response -------|
 *         |                           |                           |
 *         |                    Handle Response                    |
 *         |                           |                           |
 *         |<----- Binder Reply -------|                           |
 *         |                           |                           |
 *    Update UI                        |                           |
 *         |                           |                           |
 *    Payment Successful               |                           |
 *
 * ========================================================================
 *  RESPONSIBILITIES
 * ========================================================================
 *
 *  Client App      -> Display UI and request payment
 *  Launcher        -> Provide payment service and call backend
 *  Backend         -> Validate and process payment
 *
 *  AIDL            -> Contract between Client App and Launcher
 *  Binder          -> Communication between Android processes
 *  REST API        -> Communication between Launcher and Backend
 *
 * ========================================================================
 */
class MainActivity : ComponentActivity() {

    private var paymentService by mutableStateOf<IPaymentService?>(null)
    private var bindingRegistered by mutableStateOf(false)
    private var purchaseJob: Job? = null
    private var result by mutableStateOf("Connecting...")

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(
            name: ComponentName,
            service: IBinder
        ) {
            paymentService = IPaymentService.Stub.asInterface(service)
            result = "Connected"
        }

        override fun onServiceDisconnected(name: ComponentName) {
            disconnect("Disconnected")
        }

        override fun onBindingDied(name: ComponentName) {
            disconnect("Launcher connection lost")
        }

        override fun onNullBinding(name: ComponentName) {
            disconnect("Payment service unavailable")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val focusRequester = remember { FocusRequester() }
            val selected = remember { mutableStateOf("-1") }
            AndroidTvTestTheme {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 48.dp, vertical = 28.dp)
                ) {
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Premium - 100,000 Toman",
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(Modifier.height(20.dp))

                        Button(
                            modifier = Modifier.focusRequester(focusRequester),
                            onClick = { if (bindingRegistered) buy() else connect() }
                        ) {
                            Text(
                                when {
                                    paymentService != null -> "Buy Premium"
                                    bindingRegistered -> "Connecting..."
                                    else -> "Retry connection"
                                }
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(result, color = MaterialTheme.colorScheme.onBackground)
                    }

                    Spacer(Modifier.height(16.dp))
                    LazyColumn {
                        itemsIndexed(listOf("1", "2", "3")) { index, item ->
                            Button(
                                modifier = Modifier.focusProperties {
                                    canFocus = index != 0
                                },
                                onClick = {
                                    focusRequester.requestFocus()
                                    selected.value = item
                                }
                            ) {
                                if (selected.value == item)
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(MaterialTheme.colorScheme.error)
                                    ) {}
                                Text(text = item)
                            }
                        }
                    }

                    LazyColumn() {
                        itemsIndexed(listOf("4", "5", "6")) { index, item ->
                            Button(
                                onClick = {
                                    focusRequester.requestFocus()
                                    selected.value = item
                                }
                            ) {
                                if (selected.value == item)
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(MaterialTheme.colorScheme.error)
                                    ) {}
                                Text(text = item)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        connect()
    }

    private fun connect() {
        if (bindingRegistered) return
        val intent = Intent().setClassName(LAUNCHER_PACKAGE, "$LAUNCHER_PACKAGE.PaymentService")
        if (packageManager.resolveService(intent, 0) == null) {
            result = "Launcher not installed"
            return
        }
        val signature = packageManager.checkSignatures(packageName, LAUNCHER_PACKAGE)
        if (signature != PackageManager.SIGNATURE_MATCH) {
            result = "Launcher signature mismatch"
            return
        }

        result = "Connecting..."
        // Android requires unbindService even if bindService returns false or denies access.
        bindingRegistered = true
        try {
            if (!bindService(intent, connection, BIND_AUTO_CREATE)) {
                disconnect("Payment service unavailable")
            }
        } catch (_: SecurityException) {
            disconnect("Permission denied")
        }
    }

    private fun buy() {
        val service = paymentService ?: return
        if (purchaseJob?.isActive == true) return
        purchaseJob = lifecycleScope.launch {
            try {
                result = withContext(Dispatchers.IO) { service.buy("premium") }
            } catch (_: SecurityException) {
                disconnect("Permission denied")
            } catch (_: RemoteException) {
                disconnect("Payment service unavailable")
            }
        }
    }

    private fun disconnect(message: String) {
        purchaseJob?.cancel()
        paymentService = null
        if (bindingRegistered) {
            unbindService(connection)
            bindingRegistered = false
        }
        result = message
    }

    override fun onStop() {
        disconnect("Disconnected")
        super.onStop()
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AndroidTvTestTheme {
        Greeting("Android")
    }
}
