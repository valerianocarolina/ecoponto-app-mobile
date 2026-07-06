package com.ecoponto.mobile

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import com.ecoponto.mobile.ui.EcopontoApp
import com.ecoponto.mobile.ui.theme.EcopontoTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EcopontoTheme {
                EcopontoApp()
            }
        }
    }
}

