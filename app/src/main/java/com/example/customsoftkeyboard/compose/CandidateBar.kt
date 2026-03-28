package com.example.customsoftkeyboard.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CandidateBar(
    pinyin: String,
    candidates: List<String>,
    isChineseMode: Boolean,
    onCandidateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    val pinyinBoxHeight = 18.dp
    val pinyinFontSize = with(density) { (pinyinBoxHeight.value * 0.8f).dp.toSp() }
    
    val candidateBoxHeight = 30.dp
    val candidateFontSize = with(density) { (candidateBoxHeight.value * 0.8f).dp.toSp() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        if (isChineseMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pinyinBoxHeight),
                contentAlignment = Alignment.CenterStart
            ) {
                if (pinyin.isNotEmpty()) {
                    Text(
                        text = pinyin,
                        fontSize = pinyinFontSize,
                        lineHeight = pinyinFontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(candidateBoxHeight)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                candidates.forEachIndexed { index, candidate ->
                    CandidateItem(
                        candidate = candidate,
                        fontSize = candidateFontSize,
                        index = index,
                        onClick = { onCandidateSelected(candidate) }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pinyinBoxHeight + candidateBoxHeight),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "英文模式",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun CandidateItem(
    candidate: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    index: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .widthIn(min = 48.dp, max = 200.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = candidate,
            fontSize = fontSize,
            lineHeight = fontSize,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
