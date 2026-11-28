package com.trh.medtracker.data.remote.github.model

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class GitHubRelease(
    val id: Long,
    val tagName: String,
    val name: String,
    val body: String?,
    val draft: Boolean,
    val prerelease: Boolean,
    val createdAt: Instant,
    val publishedAt: Instant,
    val assets: List<GitHubAsset>
)

@Serializable
data class GitHubAsset(
    val id: Long,
    val name: String,
    val label: String?,
    val contentType: String,
    val size: Long,
    val downloadCount: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val browserDownloadUrl: String
)

@Serializable
data class ReferenceRangesYaml(
    val version: String,
    val source: String,
    val lastUpdated: String,
    val ranges: List<RangeEntry>
)

@Serializable
data class RangeEntry(
    val marker: String,
    val displayName: String,
    val unit: String,
    val populationKey: String,
    val populationDescription: String,
    val sexAssignedAtBirth: String?,
    val genderIdentity: String?,
    val ageMin: Int?,
    val ageMax: Int?,
    val tannerStage: Int?,
    val cyclePhase: String?,
    val hrtRegimen: String?,
    val min: Double,
    val max: Double,
    val optimalMin: Double?,
    val optimalMax: Double?,
    val criticalLow: Double?,
    val criticalHigh: Double?,
    val source: String,
    val sourceUrl: String?,
    val citation: String?
)

@Serializable
data class AlertRulesYaml(
    val version: String,
    val lastUpdated: String,
    val rules: List<AlertRuleEntry>
)

@Serializable
data class AlertRuleEntry(
    val id: String,
    val name: String,
    val description: String,
    val triggerType: String,
    val triggerConfig: Map<String, String>,
    val severity: String,
    val isEnabled: Boolean,
    val priority: Int,
    val sendPush: Boolean,
    val sendEmail: Boolean,
    val sendSms: Boolean,
    val playSound: Boolean,
    val vibrate: Boolean,
    val cooldownMinutes: Int,
    val maxPerDay: Int,
    val activeDays: List<Int>,
    val activeHoursStart: Int?,
    val activeHoursEnd: Int?,
    val targetMedicationTypes: List<String>,
    val targetMarkers: List<String>
)

@Serializable
data class FindingsJson(
    val version: String,
    val lastUpdated: String,
    val findings: List<FindingEntry>
)

@Serializable
data class FindingEntry(
    val id: String,
    val title: String,
    val summary: String,
    val detail: String,
    val category: String,
    val tags: List<String>,
    val relatedMarkers: List<String>,
    val relatedMedications: List<String>,
    val severity: String,
    val evidenceLevel: String,
    val sourceUrl: String?,
    val doi: String?
)