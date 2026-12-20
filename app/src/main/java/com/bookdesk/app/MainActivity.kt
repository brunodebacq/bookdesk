package com.bookdesk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdesk.app.ui.BookDeskViewModel
import com.bookdesk.app.ui.navigation.BookDeskAppShell
import com.bookdesk.app.ui.theme.BookDeskTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: BookDeskViewModel = hiltViewModel()
            val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()

            BookDeskTheme(dynamicColor = useDynamicColor) {
                BookDeskAppShell(viewModel = viewModel)
            }
        }
    }
}
