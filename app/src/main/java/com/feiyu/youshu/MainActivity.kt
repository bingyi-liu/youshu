package com.feiyu.youshu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.feiyu.youshu.ui.AppRoot
import com.feiyu.youshu.ui.theme.YouShuTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YouShuTheme {
                AppRoot()
            }
        }
    }
}
