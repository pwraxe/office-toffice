package com.codexdroid.officetoffice.presentation.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.presentation.ui.MainActivity
import com.codexdroid.officetoffice.utils.AppConstants

@Composable
fun PermissionHandlerScreen(
    permissions: Array<String>,
    onPermissionsGranted: () -> Unit
) {
    var allPermissionsGranted by remember { mutableStateOf(false) }
    var shouldShowRationale by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        checkPermissions(context, permissions) { granted ->
            if (granted) {
                allPermissionsGranted = true
                onPermissionsGranted()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResult ->
        val isAllGranted = permissionsResult.all { it.value }
        if (isAllGranted) {
            Log.d("PermissionStatus", "All permissions granted!")
            allPermissionsGranted = true
            onPermissionsGranted()
        } else {
            val activity = context as? MainActivity
            val shouldShowRationaleForAny = activity != null && permissions.any { permission ->
                ContextCompat.checkSelfPermission(context, permission) !=
                    PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            }
            shouldShowRationale = shouldShowRationaleForAny
        }
    }

    LaunchedEffect(Unit) {
        checkPermissions(context, permissions) { granted ->
            if (granted) {
                allPermissionsGranted = true
                onPermissionsGranted()
            } else {
                permissionLauncher.launch(permissions)
            }
        }
    }

    if (!allPermissionsGranted) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 400.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo_office),
                            contentDescription = "Office Toffice Logo",
                            modifier = Modifier.size(64.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Notification Permission",
                            fontSize = 22.sp,
                            fontFamily = AppConstants.getUbuntuFont(true),
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (shouldShowRationale) {
                                "We need notification permission to deliver your scheduled reminders on time."
                            } else {
                                "Allow notifications so Office Toffice can remind you at your scheduled time."
                            },
                            fontSize = 14.sp,
                            fontFamily = AppConstants.getUbuntuFont(false),
                            color = Color.Black.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { permissionLauncher.launch(permissions) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Grant Permissions",
                                fontFamily = AppConstants.getUbuntuFont(true)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                ).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                settingsLauncher.launch(intent)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Open App Settings",
                                fontFamily = AppConstants.getUbuntuFont(false)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun checkPermissions(
    context: Context,
    permissions: Array<String>,
    onResult: (Boolean) -> Unit
) {
    val allPermissionsGranted = permissions.all { permission ->
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }
    onResult(allPermissionsGranted)
}
