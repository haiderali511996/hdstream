package com.kestrel.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kestrel.tv.data.Notice
import com.kestrel.tv.ui.app
import com.kestrel.tv.ui.components.EmptyNote
import com.kestrel.tv.ui.components.ScreenHeader
import com.kestrel.tv.ui.theme.K
import kotlinx.coroutines.delay

@Composable
fun NoticesScreen(notices: List<Notice>) {
    val repo = app().repository
    val saved by repo.saved.collectAsStateWithLifecycle()
    // Show the unread dots on this visit, then count them as read.
    LaunchedEffect(notices) {
        if (notices.isEmpty()) return@LaunchedEffect
        delay(1500)
        repo.markNoticesRead(notices.map { it.id })
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("Notifications", "News and updates") }
        if (notices.isEmpty()) item { EmptyNote("No notifications.") }
        items(notices, key = { it.id }) { n ->
            val unread = n.id !in saved.readNotices
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(K.Ink2)
                    .border(1.dp, if (unread) Color(0x80FF5A1F) else K.Line, RoundedCornerShape(12.dp))
                    .padding(18.dp),
            ) {
                Row {
                    Text(n.date, fontFamily = K.Mono, fontSize = 12.sp, color = K.Signal, modifier = Modifier.weight(1f))
                    if (unread) Box(Modifier.size(8.dp).clip(CircleShape).background(K.Signal))
                }
                Text(n.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 4.dp))
                Text(n.body, color = K.Muted)
            }
        }
    }
}
