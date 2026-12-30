package com.jurado.shopapp.presentation.components

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.jurado.shopapp.theme.Accent
import com.jurado.shopapp.theme.AccentOnDark
import com.jurado.shopapp.theme.Background
import com.jurado.shopapp.theme.Border
import com.jurado.shopapp.theme.Surface
import com.jurado.shopapp.theme.TextSecondary

@Composable
fun StreamingPlayerCard(
    modifier: Modifier = Modifier,
    streamUrl: String = "https://www.youtube.com/watch?v=YE7VzlLtp-4",
) {
    val context = LocalContext.current
    val embedUrl = remember(streamUrl) {
        if (streamUrl.contains("youtube.com/watch?v=")) {
            val videoId = streamUrl.substringAfter("v=").substringBefore("&")
            "https://www.youtube.com/embed/$videoId"
        } else if (streamUrl.contains("youtu.be/")) {
            val videoId = streamUrl.substringAfter("youtu.be/").substringBefore("?")
            "https://www.youtube.com/embed/$videoId"
        } else {
            streamUrl
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "Reproducción en Streaming",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Background),
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        webViewClient = WebViewClient()
                        loadUrl(embedUrl)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = streamUrl,
                style = MaterialTheme.typography.bodySmall,
                color = Accent,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(streamUrl))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Accent),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "Abrir",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentOnDark,
                )
            }
        }
    }
}
