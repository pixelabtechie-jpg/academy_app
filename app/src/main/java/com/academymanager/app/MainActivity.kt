package com.academymanager.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.academymanager.shared.AppRoot
import com.academymanager.shared.platform.RazorpayCallbackBridge
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Checkout.preload(applicationContext)
        setContent {
            AppRoot()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpayCallbackBridge.dispatchSuccess(
            paymentId = paymentData?.paymentId ?: razorpayPaymentId,
            orderId = paymentData?.orderId,
            signature = paymentData?.signature
        )
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        RazorpayCallbackBridge.dispatchFailure(code = code, description = response)
    }
}
