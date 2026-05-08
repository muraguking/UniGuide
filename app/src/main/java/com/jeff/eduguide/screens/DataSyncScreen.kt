package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.ui.theme.DeepGreen
import com.jeff.eduguide.ui.theme.DmSerifDisplay
import com.jeff.eduguide.ui.theme.LightGreen
import com.jeff.eduguide.ui.theme.PlusJakartaSans
import com.jeff.eduguide.ui.theme.PureWhite
import com.jeff.eduguide.ui.theme.WarnAmber

@Composable
fun DataSyncScreen(
    onSyncComplete: () -> Unit,
    viewModel: ProgrammeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.syncComplete, uiState.isSyncing) {
        if (uiState.syncComplete && !uiState.isSyncing) {
            onSyncComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "UniGuide",
                fontFamily = DmSerifDisplay,
                fontSize = 34.sp,
                color = PureWhite
            )

            if (uiState.error == null) {
                CircularProgressIndicator(
                    color = LightGreen,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Loading 2,327 programmes\nfrom the KUCCPS database...",
                    color = LightGreen,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = PlusJakartaSans
                )
                Text(
                    text = "This only happens once",
                    color = PureWhite.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontFamily = PlusJakartaSans
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.WifiOff,
                    contentDescription = null,
                    tint = WarnAmber,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Couldn't load data.\nCheck your internet connection.",
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                    fontFamily = PlusJakartaSans
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { viewModel.syncData() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightGreen,
                        contentColor = DeepGreen
                    )
                ) {
                    Text("Try Again", fontFamily = PlusJakartaSans)
                }
            }
        }
    }
}
