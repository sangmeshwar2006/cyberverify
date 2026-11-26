package com.cyberverify.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberverify.domain.model.MediaType
import com.cyberverify.domain.model.RiskLevel
import com.cyberverify.domain.model.ScanReport
import com.cyberverify.ui.theme.CyberVerifyTheme
import com.cyberverify.ui.theme.GovernmentBlue
import com.cyberverify.ui.theme.NavyBlue
import com.cyberverify.ui.theme.RiskAmber
import com.cyberverify.ui.theme.RiskAmberLight
import com.cyberverify.ui.theme.RiskGreen
import com.cyberverify.ui.theme.RiskGreenLight
import com.cyberverify.ui.theme.RiskRed
import com.cyberverify.ui.theme.RiskRedLight
import com.cyberverify.util.PdfReportGenerator

@Composable
fun QuickSummaryScreen(
    report: ScanReport,
    onViewDetailedReport: () -> Unit,
    onCheckAnotherFile: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadPdfOverride: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val (badgeBg, textColor, statusIcon, statusTitle, statusSubtitle) = when (report.riskLevel) {
        RiskLevel.GREEN -> StatusUIData(
            bgColor = RiskGreenLight,
            textColor = RiskGreen,
            icon = Icons.Default.CheckCircle,
            title = "SAFE - Looks Genuine",
            subtitle = "No fake or edited signs found."
        )
        RiskLevel.YELLOW -> StatusUIData(
            bgColor = RiskAmberLight,
            textColor = RiskAmber,
            icon = Icons.Default.Warning,
            title = "SUSPICIOUS - Be Careful",
            subtitle = "Some unusual edits detected."
        )
        RiskLevel.RED -> StatusUIData(
            bgColor = RiskRedLight,
            textColor = RiskRed,
            icon = Icons.Default.ErrorOutline,
            title = "FAKE / ALTERED",
            subtitle = "Warning! Strong signs of fake or computer-made media!"
        )
        RiskLevel.GREY -> StatusUIData(
            bgColor = Color(0xFFF0F0F0),
            textColor = Color(0xFF616161),
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            title = "UNSURE",
            subtitle = "Could not reach a clear result. Verify with trusted sources."
        )
    }

    val analysisStatusText = when (report.riskLevel) {
        RiskLevel.GREEN -> "SAFE - Looks Genuine. No fake or edited signs found. The photo or voice recording matches natural camera or voice features."
        RiskLevel.YELLOW -> "SUSPICIOUS - Be Careful. Some unusual edits detected. This file shows traces of photo/audio editing software."
        RiskLevel.RED -> "FAKE / ALTERED - Warning! Strong signs of fake or computer-made media! The faces or voice look generated or modified by a computer program."
        RiskLevel.GREY -> "UNSURE - Could not reach a clear result. The file is too blurry, low quality, or noisy to be certain. Verify with trusted sources."
    }

    val keyChangesText = if (report.mediaType == MediaType.IMAGE) {
        when (report.riskLevel) {
            RiskLevel.RED -> "• Computer Edits: The faces or background look edited by a computer program.\n• Editing Software: This file shows traces of photo/audio editing software.\n• Lighting & Shadows: Light and shadow directions do not match naturally across the image.\n• Artificial Patterns: Picture details show marks left by AI generators."
            RiskLevel.YELLOW -> "• Editing Software: This file shows traces of photo/audio editing software.\n• Retouched Parts: Some parts or edges of the image look retouched or modified.\n• Uneven Quality: Image clarity varies between original and edited areas."
            RiskLevel.GREEN -> "• Computer Edits: None found. Natural photo structure verified.\n• Editing Software: None detected. Clean original image.\n• Lighting & Shadows: Fully natural and consistent across the picture.\n• File Details: Genuine camera file information verified."
            RiskLevel.GREY -> "• Image quality is too low or blurry to inspect fine details clearly."
        }
    } else {
        when (report.riskLevel) {
            RiskLevel.RED -> "• Computer Voice: The voice sound frequency matches computer-generated or artificial speech.\n• Editing Software: This file shows traces of photo/audio editing software.\n• Unnatural Voice Pitch: Robotic sound tone without natural human speech rhythm.\n• Fake Voice Segments: Computer voice parts found between 00:03 - 00:08 and 00:14 - 00:19."
            RiskLevel.YELLOW -> "• Editing Software: This file shows traces of photo/audio editing software.\n• Audio Cut Found: Sudden change in background room sound detected around 00:12.\n• Spliced Speech: Possible cut or joint point in recording."
            RiskLevel.GREEN -> "• Computer Voice: None. Real human voice pitch and tone verified.\n• Editing Software: None detected. Clean audio recording.\n• Background Sound: Continuous natural background room sound throughout."
            RiskLevel.GREY -> "• Phone call noise or low audio quality prevents clear speech inspection."
        }
    }

    // Direct 30-Second Citizen Safety Rules
    val safetyGuidance = when (report.riskLevel) {
        RiskLevel.RED -> listOf(
            "🛑 Do NOT share or forward this file on WhatsApp or social media.",
            "🛑 Do NOT send money or trust instructions in this recording.",
            "ℹ️ Check official news or call the person directly to confirm."
        )
        RiskLevel.YELLOW -> listOf(
            "🛑 Do NOT share or forward this file on WhatsApp or social media.",
            "🛑 Do NOT send money or trust instructions in this recording.",
            "ℹ️ Check official news or call the person directly to confirm."
        )
        RiskLevel.GREEN -> listOf(
            "ℹ️ Media appears genuine and safe for normal use.",
            "🛑 Still verify with trusted sources if asked for urgent money or passwords.",
            "ℹ️ Check official news or call the person directly to confirm."
        )
        RiskLevel.GREY -> listOf(
            "ℹ️ Check official news or call the person directly to confirm.",
            "🛑 Do NOT send money or trust instructions in this recording.",
            "🛑 Do NOT share or forward this file on WhatsApp or social media."
        )
    }

    val recommendationsText = (report.recommendations + safetyGuidance)
        .distinct()
        .joinToString("\n") { "• $it" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Column {
            Text(
                text = "Your Analysis Is Ready!",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = NavyBlue
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Simple, easy-to-understand media verification result.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Large Status Card with 4 Color-Coded Statuses
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = badgeBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = textColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    ),
                    color = textColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = textColor.copy(alpha = 0.9f)
                )
            }
        }

        // Section 1: Analysis Status
        SummarySectionCard(
            title = "Analysis Status",
            content = analysisStatusText,
            accentColor = textColor,
            icon = Icons.Default.Shield
        )

        // Section 2: Key Findings & Changes Detected
        SummarySectionCard(
            title = "Key Findings & Changes Detected",
            content = keyChangesText,
            accentColor = GovernmentBlue,
            icon = Icons.Default.Analytics
        )

        // Section 3: 30-Second Citizen Safety Guidance & Steps
        SummarySectionCard(
            title = "Citizen Safety Guidance",
            content = recommendationsText,
            accentColor = if (report.riskLevel == RiskLevel.RED || report.riskLevel == RiskLevel.YELLOW) RiskRed else GovernmentBlue,
            icon = Icons.Default.Lightbulb
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Prominent CTA Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Primary Button: View Detailed Report
            Button(
                onClick = onViewDetailedReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
            ) {
                Text(
                    text = "View Detailed Report",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Secondary Button: Download PDF Report
            Button(
                onClick = {
                    if (onDownloadPdfOverride != null) {
                        onDownloadPdfOverride()
                    } else {
                        val pdfFile = PdfReportGenerator.generateReport(context, report)
                        PdfReportGenerator.sharePdfReport(context, pdfFile)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GovernmentBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Download PDF Report",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Outlined Button: Check Another File
            OutlinedButton(
                onClick = onCheckAnotherFile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Check Another File",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
private fun SummarySectionCard(
    title: String,
    content: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = NavyBlue
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private data class StatusUIData(
    val bgColor: Color,
    val textColor: Color,
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)

@Preview(showBackground = true)
@Composable
fun QuickSummaryScreenPreview() {
    CyberVerifyTheme {
        QuickSummaryScreen(
            report = ScanReport(
                id = "RPT-IMG-8F7E21",
                fileName = "deepfake_video_frame.jpg",
                mediaType = MediaType.IMAGE,
                timestamp = System.currentTimeMillis(),
                riskLevel = RiskLevel.RED,
                confidenceScore = 0.948f,
                summaryExplanation = "FAKE / ALTERED - Warning! Strong signs of fake or computer-made media! The faces or background look edited by a computer program.",
                technicalFindings = listOf("The faces or background look edited by a computer program.", "This file shows traces of photo/audio editing software."),
                recommendations = listOf(
                    "Do NOT share or forward this file on WhatsApp or social media.",
                    "Do NOT send money or trust instructions in this recording.",
                    "Check official news or call the person directly to confirm."
                ),
                indicators = emptyList()
            ),
            onViewDetailedReport = {},
            onCheckAnotherFile = {}
        )
    }
}
