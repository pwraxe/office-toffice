package com.codexdroid.officetoffice.presentation.ui

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.codexdroid.officetoffice.data.model.TaskData
import com.codexdroid.officetoffice.presentation.theme.OfficeTofficeTheme
import com.codexdroid.officetoffice.presentation.ui.navigations.AppNavigation
import com.codexdroid.officetoffice.presentation.ui.screens.PermissionHandlerScreen
import com.codexdroid.officetoffice.presentation.viewmodels.TaskViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requiredPermission = mutableListOf<String>()
    private var taskViewModel: TaskViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requiredPermission.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val vm: TaskViewModel = hiltViewModel()
            taskViewModel = vm
            OfficeTofficeTheme {
                var isAllPermissionGranted by remember { mutableStateOf(false) }

                if (isAllPermissionGranted) {
                    AppNavigation(vm)
                } else {
                    PermissionHandlerScreen(
                        permissions = requiredPermission.toTypedArray(),
                        onPermissionsGranted = {
                            isAllPermissionGranted = true
                        }
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                taskViewModel?.let { vm ->
                    vm.updateSelectedTask(TaskData())
                    vm.updateOpenNewTaskDialogToEdit(isOpen = true, forEdit = false)
                }
                true
            }
            KeyEvent.KEYCODE_VOLUME_UP -> {
                taskViewModel?.makeOnboardingUnDone()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
