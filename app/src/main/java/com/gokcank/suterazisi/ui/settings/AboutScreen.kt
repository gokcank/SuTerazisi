package com.gokcank.suterazisi.ui.settings

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gokcank.suterazisi.R
import com.gokcank.suterazisi.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.about_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(id = R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.developer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            val subject = stringResource(id = R.string.bug_report_subject)
            val bodyTemplate = stringResource(id = R.string.bug_report_body)
            val privacyPolicyUrl = stringResource(id = R.string.privacy_policy_url)
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(onClick = { sendBugReport(context, subject, bodyTemplate) }) {
                    Text(text = stringResource(id = R.string.bug_report))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                androidx.compose.material3.OutlinedButton(onClick = { 
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(privacyPolicyUrl))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(context, "Hata: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }) {
                    Text(text = stringResource(id = R.string.privacy_policy))
                }
            }
        }
    }
}

private fun getLogcatOutput(): String {
    return try {
        val process = Runtime.getRuntime().exec(arrayOf("logcat", "-d", "-t", "100"))
        val bufferedReader = java.io.BufferedReader(java.io.InputStreamReader(process.inputStream))
        val log = java.lang.StringBuilder()
        var line: String?
        while (bufferedReader.readLine().also { line = it } != null) {
            log.append(line).append("\n")
        }
        
        if (log.isEmpty()) {
            val errorReader = java.io.BufferedReader(java.io.InputStreamReader(process.errorStream))
            while (errorReader.readLine().also { line = it } != null) {
                log.append(line).append("\n")
            }
            if (log.isEmpty()) {
                return "Logcat returned empty."
            }
        }
        log.toString()
    } catch (e: Exception) {
        "Logcat retrieved failed: ${e.message}"
    }
}

private fun sendBugReport(context: Context, subject: String, bodyTemplate: String) {
    val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
    val androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    val appVersion = BuildConfig.VERSION_NAME
    
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val hasAccel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
    val sensorStatus = if (hasAccel) "Accelerometer Present" else "Accelerometer Missing"
    
    var body = bodyTemplate.format(deviceName, androidVersion, appVersion, sensorStatus)
    body += "\n=== LOGCAT (Last 100 lines) ===\n" + getLogcatOutput()

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(BuildConfig.SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        val chooser = Intent.createChooser(intent, "Send Email")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Hata: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}
