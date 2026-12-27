package com.example.androidtvtest

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * ========================================================================
 *                 ANDROID TV - IN APP PAYMENT ARCHITECTURE
 * ========================================================================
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

    private var paymentService: IPaymentService? = null
    private var result by mutableStateOf("Connecting...")

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(
            name: ComponentName?,
            service: IBinder?
        ) {
            paymentService = IPaymentService.Stub.asInterface(service)
            result = "Connected"
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            paymentService = null
            result = "Disconnected"
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = Intent(this, PaymentService::class.java)

        bindService(intent, connection, BIND_AUTO_CREATE)

        setContent {
            val focusRequester = remember { FocusRequester() }
            val selected = remember { mutableStateOf("-1") }
            AndroidTvTestTheme {
                Column {
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Premium - 100,000 Toman")

                        Spacer(Modifier.height(20.dp))

                        Button(
                            modifier = Modifier.focusRequester(focusRequester),
                            onClick = ::buy
                        ) {
                            Text("Buy Premium")
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(result)
                    }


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

    private fun buy() {
        lifecycleScope.launch {
            result = try {
                withContext(Dispatchers.IO) {
                    paymentService?.buy("premium")
                }
            } catch (exception: Exception) {
                "Payment service unAvailable"
            } ?: "failed to connect service"
        }
    }

    override fun onDestroy() {
        unbindService(connection)
        super.onDestroy()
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