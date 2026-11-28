package com.trh.medtracker.data.remote.github

import com.trh.medtracker.data.local.entity.AlertRule
import com.trh.medtracker.data.local.entity.AlertSeverity
import com.trh.medtracker.data.local.entity.LabUnit
import com.trh.medtracker.data.local.entity.ReferenceRange
import com.trh.medtracker.data.local.entity.SyncStatus
import com.trh.medtracker.data.remote.github.api.GitHubApi
import com.trh.medtracker.data.remote.github.api.GitHubConfig
import com.trh.medtracker.data.remote.github.model.*
import com.trh.medtracker.domain.model.Result
import com.trh.medtracker.domain.model.RepositoryModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.yaml.Yaml
import okhttp3.ResponseBody
import org.yaml.snakeyaml.Yaml as SnakeYaml
import java.io.IOException
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitHubRepository @Inject constructor(
    private val api: GitHubApi,
    private val config: GitHubConfig
) {

    private val json = Json { ignoreUnknownKeys = true }
    private val yaml = SnakeYaml()

    /**
     * Fetch and parse reference ranges from GitHub release asset.
     */
    suspend fun fetchReferenceRanges(): Result<List<ReferenceRange>> = try {
        val assetUrl = getAssetUrl(config.rangesAssetName)
        val response = api.downloadYaml(assetUrl)

        if (!response.isSuccessful) {
            return Result.Error("Failed to download ranges.yaml: ${response.code()} ${response.message()}")
        }

        val yamlContent = response.body()?.string() ?: return Result.Error("Empty response body")
        val parsed = parseYaml<ReferenceRangesYaml>(yamlContent)
        val ranges = parsed.ranges.map { entry -> entry.toEntity(config.sourceUrl) }

        Result.Success(ranges)
    } catch (e: Exception) {
        Result.Error("Failed to fetch reference ranges", e)
    }

    /**
     * Fetch and parse alert rules from GitHub release asset.
     */
    suspend fun fetchAlertRules(): Result<List<AlertRule>> = try {
        val assetUrl = getAssetUrl(config.alertsAssetName)
        val response = api.downloadYaml(assetUrl)

        if (!response.isSuccessful) {
            return Result.Error("Failed to download alerts.yaml: ${response.code()} ${response.message()}")
        }

        val yamlContent = response.body()?.string() ?: return Result.Error("Empty response body")
        val parsed = parseYaml<AlertRulesYaml>(yamlContent)
        val rules = parsed.rules.map { entry -> entry.toEntity() }

        Result.Success(rules)
    } catch (e: Exception) {
        Result.Error("Failed to fetch alert rules", e)
    }

    /**
     * Fetch clinical findings/knowledge base from GitHub release asset.
     */
    suspend fun fetchFindings(): Result<List<FindingEntry>> = try {
        val assetUrl = getAssetUrl(config.findingsAssetName)
        val response = api.downloadJson(assetUrl)

        if (!response.isSuccessful) {
            return Result.Error("Failed to download findings.json: ${response.code()} ${response.message()}")
        }

        val jsonContent = response.body()?.string() ?: return Result.Error("Empty response body")
        val parsed = json.decodeFromString<FindingsJson>(jsonContent)

        Result.Success(parsed.findings)
    } catch (e: Exception) {
        Result.Error("Failed to fetch findings", e)
    }

    /**
     * Check for updates by comparing release tag.
     */
    suspend fun checkForUpdates(currentTag: String?): Result<Boolean> = try {
        val releaseResponse = if (config.releaseTag != null) {
            api.getReleaseByTag(config.owner, config.repo, config.releaseTag!!)
        } else {
            api.getLatestRelease(config.owner, config.repo)
        }

        if (!releaseResponse.isSuccessful) {
            return Result.Error("Failed to check for updates: ${releaseResponse.code()}")
        }

        val latestTag = releaseResponse.body()?.tagName
        val hasUpdate = currentTag == null || currentTag != latestTag

        Result.Success(hasUpdate)
    } catch (e: Exception) {
        Result.Error("Failed to check for updates", e)
    }

    /**
     * Get the download URL for a specific asset in the latest release.
     */
    private suspend fun getAssetUrl(assetName: String): String {
        val releaseResponse = if (config.releaseTag != null) {
            api.getReleaseByTag(config.owner, config.repo, config.releaseTag!!)
        } else {
            api.getLatestRelease(config.owner, config.repo)
        }

        if (!releaseResponse.isSuccessful) {
            throw IOException("Failed to get release: ${releaseResponse.code()}")
        }

        val release = releaseResponse.body()!!
        val asset = release.assets.find { it.name == assetName }
            ?: throw IOException("Asset not found: $assetName")

        return asset.browserDownloadUrl
    }

    private fun <T> parseYaml(content: String): T {
        return yaml.load(content) as T
    }
}

// Extension functions to convert YAML models to entities

private fun RangeEntry.toEntity(sourceUrl: String?): ReferenceRange {
    return ReferenceRange(
        id = UUID.randomUUID().toString(),
        marker = marker,
        displayName = displayName,
        unit = LabUnit.valueOf(unit.uppercase().replace("/", "_").replace("-", "_")),
        populationKey = populationKey,
        populationDescription = populationDescription,
        sexAssignedAtBirth = sexAssignedAtBirth?.let { ReferenceRange.Sex.valueOf(it.uppercase()) },
        genderIdentity = genderIdentity?.let { ReferenceRange.Gender.valueOf(it.uppercase()) },
        ageMin = ageMin,
        ageMax = ageMax,
        tannerStage = tannerStage,
        cyclePhase = cyclePhase?.let { ReferenceRange.CyclePhase.valueOf(it.uppercase()) },
        hrtRegimen = hrtRegimen,
        min = min,
        max = max,
        optimalMin = optimalMin,
        optimalMax = optimalMax,
        criticalLow = criticalLow,
        criticalHigh = criticalHigh,
        source = ReferenceRange.RangeSource.valueOf(source.uppercase().replace(" ", "_")),
        sourceUrl = sourceUrl,
        citation = citation,
        version = "1.0",
        effectiveDate = Instant.now(),
        isActive = true,
        isDefault = true,
        syncStatus = SyncStatus.SYNCED
    )
}

private fun AlertRuleEntry.toEntity(): AlertRule {
    return AlertRule(
        id = id,
        name = name,
        description = description,
        triggerType = AlertRule.TriggerType.valueOf(triggerType.uppercase()),
        triggerConfig = triggerConfig,
        severity = AlertSeverity.valueOf(severity.uppercase()),
        isEnabled = isEnabled,
        priority = priority,
        sendPush = sendPush,
        sendEmail = sendEmail,
        sendSms = sendSms,
        playSound = playSound,
        vibrate = vibrate,
        cooldownMinutes = cooldownMinutes,
        maxPerDay = maxPerDay,
        activeDays = activeDays,
        activeHoursStart = activeHoursStart,
        activeHoursEnd = activeHoursEnd,
        targetMedicationIds = targetMedicationTypes, // Will be resolved to IDs later
        createdAt = Instant.now(),
        syncStatus = SyncStatus.SYNCED
    )
}

// Re-export for convenience
typealias FindingEntry = com.trh.medtracker.data.remote.github.model.FindingEntry