package org.ufku.ii6task

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

import ii6task.composeapp.generated.resources.Res
import ii6task.composeapp.generated.resources.compose_multiplatform
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

@Composable
@Preview
fun App() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val server = Server()
            val (response, time) = server.setRequest()
            ChatResponseView(response, time)
        }
    }
}

@Composable
fun ChatResponseView(
    response: ChatResponse?,
    elapsedMs: Long?,
    modifier: Modifier = Modifier
) {
    val answer = response?.choices?.firstOrNull()?.message?.content ?: "Нет ответа 🤖"
    val usage = response?.usage

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        tonalElevation = 6.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .background(Color(0xFF121212))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ответ модели:",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBB86FC)
            )

            Text(
                text = answer,
                color = Color.White,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                textAlign = TextAlign.Start
            )

            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.Gray.copy(alpha = 0.5f)
            )

            Text(
                text = "Время выполнения: ${elapsedMs ?: "?"} мс",
                color = Color(0xFFB0BEC5),
                fontSize = 14.sp
            )

            Text(
                text = buildString {
                    append("Токены: ")
                    append("prompt=${usage?.prompt_tokens ?: "?"}, ")
                    append("completion=${usage?.completion_tokens ?: "?"}, ")
                    append("total=${usage?.total_tokens ?: "?"}")
                },
                color = Color(0xFFB0BEC5),
                fontSize = 14.sp
            )
        }
    }
}