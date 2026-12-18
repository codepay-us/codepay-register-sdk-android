package com.codepay.register.sdk.demo

import android.app.Activity
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import com.alibaba.fastjson.JSON
import com.codepay.register.sdk.client.ECRHubClient
import com.codepay.register.sdk.client.payment.PaymentRequestParams
import com.codepay.register.sdk.client.payment.PaymentResponseParams
import com.codepay.register.sdk.listener.ECRHubResponseCallBack
import kotlinx.android.synthetic.main.activity_balance_query.radio_group_card_brand
import kotlinx.android.synthetic.main.activity_balance_query.tv_btn_1
import kotlinx.android.synthetic.main.activity_balance_query.tv_btn_2
import kotlinx.android.synthetic.main.activity_balance_query.tv_btn_3
import java.math.BigDecimal

class BalanceQueryActivity : Activity() {

    companion object {
        lateinit var mClient: ECRHubClient
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_balance_query)
        tv_btn_2.setOnClickListener {
            finish()
        }
        // EBT 余额查询（Balance Inquiry，trans_type = 27，topic = ecrhub.pay.ebt.balance.inquiry）
        tv_btn_1.setOnClickListener {
            val selectedCardBrandId = radio_group_card_brand.checkedRadioButtonId
            if (selectedCardBrandId == -1) {
                Toast.makeText(this, "Please select EBT account type", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val cardBrand = findViewById<RadioButton>(selectedCardBrandId).text.toString().trim()
            val params = PaymentRequestParams()
            params.app_id = "wz2b6cef2f18008ee7"
            params.card_brand = cardBrand
            runOnUiThread {
                tv_btn_3.text = "Send EBT Balance Inquiry data --> " + params.toJSON().toString()
            }
            mClient.payment.ebtBalanceInquiry(params, object : ECRHubResponseCallBack {
                override fun onError(errorCode: String?, errorMsg: String?) {
                    runOnUiThread {
                        tv_btn_3.text = tv_btn_3.text.toString() + "\n" + "Failure:" + errorMsg
                    }
                }

                override fun onSuccess(data: PaymentResponseParams?) {
                    runOnUiThread {
                        tv_btn_3.text =
                            tv_btn_3.text.toString() + "\n" + "Result:" + JSON.toJSON(data)
                        if (data?.response_code == "000") {
                            // 余额为最小货币单位（分），换算后展示
                            val balanceInCents = data.biz_data?.ebt_balance_amount
                            val balance = balanceInCents?.toBigDecimalOrNull()?.divide(BigDecimal(100))
                            tv_btn_3.text =
                                tv_btn_3.text.toString() + "\n" + "EBT Balance: " + balance
                        } else {
                            tv_btn_3.text = tv_btn_3.text.toString() + "\n" + "Failure:" + data?.response_msg
                        }
                    }
                }

            })
        }
    }
}
