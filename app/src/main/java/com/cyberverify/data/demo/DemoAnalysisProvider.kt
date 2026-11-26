package com.cyberverify.data.demo

import com.cyberverify.domain.model.Indicator
import com.cyberverify.domain.model.MediaType
import com.cyberverify.domain.model.RiskLevel
import com.cyberverify.domain.model.ScanReport
import com.cyberverify.domain.model.SuspiciousSegment
import kotlinx.coroutines.delay
import java.util.UUID

object DemoAnalysisProvider {

    suspend fun generateAnalysis(
        fileName: String,
        mediaType: MediaType,
        mediaUri: String? = null,
        simulateDelayMs: Long = 1200L
    ): ScanReport {
        if (simulateDelayMs > 0) {
            delay(simulateDelayMs)
        }

        val nameLower = fileName.lowercase()
        val isGrey = nameLower.contains("grey") || nameLower.contains("gray") ||
                nameLower.contains("unknown") || nameLower.contains("inconclusive") ||
                nameLower.contains("blur") || nameLower.contains("corrupt")
        val isRed = nameLower.contains("fake") || nameLower.contains("ai") ||
                nameLower.contains("deepfake") || nameLower.contains("synth") ||
                nameLower.contains("clone") || nameLower.contains("gen") ||
                nameLower.contains("manipulated")
        val isYellow = nameLower.contains("suspicious") || nameLower.contains("edit") ||
                nameLower.contains("mod") || nameLower.contains("tamper") ||
                nameLower.contains("sample")

        val riskLevel = when {
            isGrey -> RiskLevel.GREY
            isRed -> RiskLevel.RED
            isYellow -> RiskLevel.YELLOW
            else -> RiskLevel.GREEN
        }

        return when (mediaType) {
            MediaType.IMAGE -> generateImageReport(fileName, mediaUri, riskLevel)
            MediaType.AUDIO -> generateAudioReport(fileName, mediaUri, riskLevel)
        }
    }

    private fun generateImageReport(
        fileName: String,
        mediaUri: String?,
        riskLevel: RiskLevel
    ): ScanReport {
        val reportId = "RPT-IMG-" + UUID.nameUUIDFromBytes(fileName.toByteArray()).toString().take(8).uppercase()
        val timestamp = System.currentTimeMillis()

        return when (riskLevel) {
            RiskLevel.RED -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.IMAGE,
                timestamp = timestamp,
                riskLevel = RiskLevel.RED,
                confidenceScore = 0.948f,
                summaryExplanation = "FAKE / ALTERED - Warning! Strong signs of fake or computer-made media! The faces or background look edited by a computer program, and this file shows traces of photo editing software.",
                technicalFindings = listOf(
                    "The faces or background look edited by a computer program.",
                    "This file shows traces of photo/audio editing software.",
                    "Unnatural light and shadow mismatches between subject and background.",
                    "Image pattern marks indicate artificial AI generation."
                ),
                recommendations = listOf(
                    "Do NOT share or forward this file on WhatsApp or social media.",
                    "Do NOT send money or trust instructions in this recording or image.",
                    "Check official news or call the person directly to confirm."
                ),
                indicators = listOf(
                    Indicator("Computer-Edited Image", "The faces or background look edited by a computer program.", true, 96.2f),
                    Indicator("Editing Software Traces", "This file shows traces of photo/audio editing software.", true, 91.0f),
                    Indicator("Unnatural Lighting", "Lighting and shadows do not match naturally across the photo.", true, 94.5f),
                    Indicator("AI Generator Pattern", "Picture details show computer-made generation marks.", true, 88.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify SimpleGuard Scanner v2.4",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Dimensions" to "2048 x 2048 px",
                    "Format" to "JPEG Image",
                    "Camera Tag" to "Not Found (Computer Export)",
                    "Software Tag" to "Photo Editing / AI Program"
                )
            )
            RiskLevel.YELLOW -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.IMAGE,
                timestamp = timestamp,
                riskLevel = RiskLevel.YELLOW,
                confidenceScore = 0.734f,
                summaryExplanation = "SUSPICIOUS - Be Careful. Some unusual edits detected. The image appears retouched or modified using photo editing software.",
                technicalFindings = listOf(
                    "This file shows traces of photo/audio editing software.",
                    "Some parts or edges of the image look retouched or modified.",
                    "Image compression quality is uneven across modified areas."
                ),
                recommendations = listOf(
                    "Exercise caution before sharing or trusting this image.",
                    "Check official news or call the person directly to confirm.",
                    "Request original unedited photo straight from the sender's camera."
                ),
                indicators = listOf(
                    Indicator("Editing Software Traces", "This file shows traces of photo/audio editing software.", true, 76.5f),
                    Indicator("Unusual Edits Detected", "Some regions of the image show signs of retouching.", true, 72.0f),
                    Indicator("Uneven Image Quality", "Image clarity varies between original and edited areas.", true, 61.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify SimpleGuard Scanner v2.4",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Dimensions" to "1920 x 1080 px",
                    "Format" to "JPEG Image",
                    "Camera Model" to "Samsung Galaxy S23",
                    "Software Tag" to "Photo Editor Modified"
                )
            )
            RiskLevel.GREEN -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.IMAGE,
                timestamp = timestamp,
                riskLevel = RiskLevel.GREEN,
                confidenceScore = 0.965f,
                summaryExplanation = "SAFE - Looks Genuine. No fake or edited signs found. The photo structure, lighting, and camera details look natural and real.",
                technicalFindings = listOf(
                    "No computer edits or AI artificial patterns found.",
                    "Lighting and shadows look completely natural and real.",
                    "Genuine camera settings and original file information verified."
                ),
                recommendations = listOf(
                    "This file looks authentic and safe.",
                    "Keep this report as proof of genuine media."
                ),
                indicators = listOf(
                    Indicator("Natural Photo Quality", "Clean photo structure with no computer edits", false, 5.0f),
                    Indicator("Real Lighting", "Natural light and shadows match physical environment", false, 4.0f),
                    Indicator("Genuine Camera File", "Original camera manufacturer details present", false, 3.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify SimpleGuard Scanner v2.4",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Dimensions" to "4032 x 3024 px",
                    "Format" to "JPEG Image",
                    "Camera Model" to "iPhone 15 Pro",
                    "Software Tag" to "Original Camera App"
                )
            )
            RiskLevel.GREY -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.IMAGE,
                timestamp = timestamp,
                riskLevel = RiskLevel.GREY,
                confidenceScore = 0.420f,
                summaryExplanation = "UNSURE - Could not reach a clear result. The image is too small, blurry, or heavily compressed to check properly. Verify with trusted sources.",
                technicalFindings = listOf(
                    "Image is too blurry or low resolution for a clear check.",
                    "File details were removed by chat or social media apps."
                ),
                recommendations = listOf(
                    "Check official news or call the person directly to confirm.",
                    "Try uploading a clearer or original high-quality version of the file."
                ),
                indicators = listOf(
                    Indicator("Low Quality Image", "Blurry image makes it hard to verify fake or real status", true, 48.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify SimpleGuard Scanner v2.4",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Dimensions" to "480 x 360 px",
                    "Format" to "WEBP Image",
                    "Status" to "Inconclusive / Blurry Image"
                )
            )
        }
    }

    private fun generateAudioReport(
        fileName: String,
        mediaUri: String?,
        riskLevel: RiskLevel
    ): ScanReport {
        val reportId = "RPT-AUD-" + UUID.nameUUIDFromBytes(fileName.toByteArray()).toString().take(8).uppercase()
        val timestamp = System.currentTimeMillis()

        return when (riskLevel) {
            RiskLevel.RED -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.AUDIO,
                timestamp = timestamp,
                riskLevel = RiskLevel.RED,
                confidenceScore = 0.952f,
                summaryExplanation = "FAKE / ALTERED - Warning! Strong signs of fake or computer-made media! The voice sound frequency matches computer-generated or artificial speech, and this file shows traces of audio editing software.",
                technicalFindings = listOf(
                    "The voice sound frequency matches computer-generated or artificial speech.",
                    "This file shows traces of photo/audio editing software.",
                    "Unnatural voice tone and robotic speech patterns detected.",
                    "Fake computer voice segments found at 00:03 - 00:08 and 00:14 - 00:19."
                ),
                recommendations = listOf(
                    "Do NOT send money or trust instructions in this recording.",
                    "Do NOT share or forward this file on WhatsApp or social media.",
                    "Check official news or call the person directly to confirm."
                ),
                indicators = listOf(
                    Indicator("Computer Voice Sound", "The voice sound frequency matches computer-generated speech.", true, 97.0f),
                    Indicator("Editing Software Traces", "This file shows traces of photo/audio editing software.", true, 93.5f),
                    Indicator("Unnatural Voice Pitch", "Robotic sound without natural human speech rhythm.", true, 91.2f),
                    Indicator("Fake Voice Segments", "Computer-created voice parts found in timeline.", true, 95.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify VoiceGuard Scanner v3.1",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Duration" to "00:48",
                    "Format" to "AAC Audio",
                    "Voice Type" to "Artificial Speech Match"
                ),
                suspiciousSegments = listOf(
                    SuspiciousSegment(3200L, 8500L, "Fake Computer Voice (00:03 - 00:08)", RiskLevel.RED),
                    SuspiciousSegment(14200L, 19800L, "Unnatural Voice Pitch Jump (00:14 - 00:19)", RiskLevel.RED)
                )
            )
            RiskLevel.YELLOW -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.AUDIO,
                timestamp = timestamp,
                riskLevel = RiskLevel.YELLOW,
                confidenceScore = 0.710f,
                summaryExplanation = "SUSPICIOUS - Be Careful. Some unusual edits detected. This voice recording shows signs of audio editing software or spliced speech.",
                technicalFindings = listOf(
                    "This file shows traces of photo/audio editing software.",
                    "Audio edit cut or spliced speech detected around 00:12.",
                    "Sudden drop in background room sound during conversation."
                ),
                recommendations = listOf(
                    "Do NOT send money or trust instructions in this recording.",
                    "Check official news or call the person directly to confirm."
                ),
                indicators = listOf(
                    Indicator("Audio Cut / Joint Detected", "Background sound changes abruptly at 00:12", true, 74.0f),
                    Indicator("Editing Software Traces", "This file shows traces of photo/audio editing software.", true, 68.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify VoiceGuard Scanner v3.1",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Duration" to "01:15",
                    "Format" to "MP3 Audio",
                    "Status" to "Audio Edit Cut Flagged"
                ),
                suspiciousSegments = listOf(
                    SuspiciousSegment(12000L, 15500L, "Audio Edit Cut (00:12 - 00:15)", RiskLevel.YELLOW)
                )
            )
            RiskLevel.GREEN -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.AUDIO,
                timestamp = timestamp,
                riskLevel = RiskLevel.GREEN,
                confidenceScore = 0.971f,
                summaryExplanation = "SAFE - Looks Genuine. No fake or edited signs found. Real human voice tone, natural speech rhythm, and continuous background sound confirmed.",
                technicalFindings = listOf(
                    "Real human voice tone and natural speech rhythm verified.",
                    "No computer-generated speech or artificial voice cuts found.",
                    "Continuous natural background room sound throughout recording."
                ),
                recommendations = listOf(
                    "Voice recording looks genuine and real.",
                    "Call person directly if recording requests urgent favors."
                ),
                indicators = listOf(
                    Indicator("Real Human Voice", "Natural human speech rhythm and tone verified", false, 5.0f),
                    Indicator("Clean Audio Timeline", "No voice cuts or artificial edits detected", false, 4.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify VoiceGuard Scanner v3.1",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Duration" to "02:10",
                    "Format" to "WAV Audio",
                    "Status" to "Authentic Human Voice"
                )
            )
            RiskLevel.GREY -> ScanReport(
                id = reportId,
                fileName = fileName,
                mediaType = MediaType.AUDIO,
                timestamp = timestamp,
                riskLevel = RiskLevel.GREY,
                confidenceScore = 0.380f,
                summaryExplanation = "UNSURE - Could not reach a clear result. Heavy background noise or low phone call quality prevents a clear voice check. Verify with trusted sources.",
                technicalFindings = listOf(
                    "High background noise or low call quality hides voice details.",
                    "Cannot reach a clear conclusion due to noise level."
                ),
                recommendations = listOf(
                    "Check official news or call the person directly to confirm.",
                    "Try testing a clearer recording without phone line noise."
                ),
                indicators = listOf(
                    Indicator("Low Audio Quality", "Heavy noise hides speech sound details", true, 42.0f)
                ),
                heatmapUri = mediaUri,
                mediaUri = mediaUri,
                modelName = "CyberVerify VoiceGuard Scanner v3.1",
                metadataInfo = mapOf(
                    "File Name" to fileName,
                    "Duration" to "00:22",
                    "Format" to "GSM Telephony",
                    "Status" to "Inconclusive / High Noise"
                )
            )
        }
    }
}
