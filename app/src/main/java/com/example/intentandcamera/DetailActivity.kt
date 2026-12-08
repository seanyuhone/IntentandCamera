package com.example.intentandcamera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.intentandcamera.ui.theme.IntentAndCameraTheme
import androidx.activity.compose.LocalActivity

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentAndCameraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DetailScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
@Composable
fun DetailScreen(modifier: Modifier = Modifier) {
// 取得當前的 Activity 實例
    val activity = LocalActivity.current

    Column(modifier = modifier){
        Text(text = "這是第二個 Activity 畫面！")

        Button(onClick = {
// 呼叫 finish() 關閉當前 Activity 並返回上一頁
            activity?.finish()
        }) {
            Text("關閉畫面返回主頁")
        }
    }
}