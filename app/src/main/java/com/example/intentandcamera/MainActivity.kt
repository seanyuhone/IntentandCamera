package com.example.intentandcamera

import android.app.SearchManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.intentandcamera.ui.theme.IntentAndCameraTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import kotlin.jvm.java

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentAndCameraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                    CameraPermission(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    // 取得 Compose 目前的 Context
    val context = LocalContext.current

    Column(modifier = modifier){
        Text(text = "這是第一個 Activity 畫面！")

        Button(
            onClick = {
                // 建立顯式 Intent，明確指定目標為 DetailActivity
                val intent = Intent(context, DetailActivity::class.java)

                // 啟動 Activity
                context.startActivity(intent)
            }) {
            Text("開啟 DetailActivity")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            // 使用 apply 區塊，明確示範 action 與 data 屬性的設定
            val intent = Intent().apply {
                // 設定 Action (動作：檢視/開啟)
                action = Intent.ACTION_VIEW

                // 設定 Data (資料：網址 URI)
                data = Uri.parse("https://www.pu.edu.tw")
            }

            context.startActivity(intent)
        }) {
            Text("開啟 靜宜大學 首頁")
        }
        Spacer(modifier = Modifier.height(16.dp))
        // 郵件主旨
        val subject = Uri.encode("測試信")
        // 郵件本文
        val body = Uri.encode("子青老師您好：\n\n我是修習 Android App 課程的學生")

        Button(onClick = {
            val intent = Intent().apply {
                action = Intent.ACTION_SENDTO
                data = Uri.parse("mailto:tcyang@gm.pu.edu.tw?subject=$subject&body=$body")
            }
            try {
            context.startActivity(intent)
            } catch (e: Exception) {
                // 找不到支援的 App 時執行的備用方案
                Toast.makeText(context,
                    "未找到支援的郵件應用程式",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }) {
            Text("寄信給 子青老師")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val intent = Intent().apply {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts(
                    "package",
                    context.packageName,
                    null
                )
            }
            context.startActivity(intent)
        }) {
            Text("開啟本 App 設定頁")
        }
    }
}
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(modifier: Modifier = Modifier) {
    // 宣告權限狀態
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    val context = LocalContext.current

    // 記錄 App 這次或過去是否在 UI 上發動過權限請求
    //var hasRequestedPermission by remember {
    //    mutableStateOf(false)
    //}

// 改用 rememberSaveable 保持狀態
    // 確保旋轉螢幕或 Recomposition 後狀態不會遺失
    var hasRequestedPermission by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            // 情況 A:已授權
            cameraPermissionState.status.isGranted -> {
                Text("✅ 權限已允許,可以使用相機!")
            }

            // 情況 B:使用者拒絕過,需要說明為什麼需要權限
            cameraPermissionState.status.shouldShowRationale -> {
                Text("⚠️ 需要相機權限才能自拍及辨識。")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        hasRequestedPermission = true
                        cameraPermissionState.launchPermissionRequest()
                    }
                ) {
                    Text("再次請求授權")
                }
            }

            // 情況 C：初次開啟 App 或是其他未授權狀態 (shouldShowRationale 為 false)
            // 需透過 hasRequestedPermission 拆分為「第一次」與「永久拒絕」
            else -> {
                if (!hasRequestedPermission) {
                    // C-1：初次開啟 App
                    Button(
                        onClick = {
                            hasRequestedPermission = true
                            cameraPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("請求相機權限")
                    }
                } else {
                    // C-2：點擊過請求但 shouldShowRationale 仍為 false -> 代表被「永久拒絕」
                    Text("❌ 相機權限已被永久關閉，請前往系統設定手動開啟。")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            // 開啟手機系統設定頁面
                            val intent = Intent().apply {
                                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                data = Uri.fromParts(
                                    "package",
                                    context.packageName,
                                    null
                                )
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Text("前往系統設定開啟")
                    }
                }
            }
        }
    }
}
