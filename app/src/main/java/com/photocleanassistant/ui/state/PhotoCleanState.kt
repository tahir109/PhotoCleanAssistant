package com.photocleanassistant.ui.state

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf

data class DashboardState(
    val storageUsedGb: Double,
    val storageTotalGb: Double,
    val reclaimableGb: Double,
    val badges: List<String>,
    val lastScanStatus: String
)

data class ScanRule(
    val id: String,
    val title: String,
    val description: String,
    val pro: Boolean = false,
    val enabled: Boolean = true
)

data class ScanConfigurationState(
    val rules: List<ScanRule>,
    val similarityThreshold: Int,
    val sourcePriority: String
)

data class ScanProgressState(
    val metadataProgress: Int,
    val similarityProgress: Int,
    val currentFolder: String,
    val etaMinutes: Int,
    val isPaused: Boolean = false
)

data class ClusterItem(
    val id: String,
    val label: String,
    val size: String,
    val source: String,
    val isRecommended: Boolean = false,
    val qualityNote: String = "",
    val accentColor: Long = 0xFFE0F2FE
)

data class ClusterState(
    val id: String,
    val matchPercent: Int,
    val reason: String,
    val items: List<ClusterItem>
)

data class PreviewPhoto(
    val id: String,
    val title: String,
    val source: String,
    val size: String,
    val resolution: String,
    val timestamp: String,
    val qualityNotes: List<String>,
    val similarityScore: Int
)

data class CompareState(
    val matchReason: String,
    val keepCandidate: PreviewPhoto,
    val altCandidate: PreviewPhoto,
    val suggestions: List<String>
)

data class CleanupDuplicate(
    val id: String,
    val label: String,
    val source: String,
    val size: String,
    val linkText: String,
    val opened: Boolean = false
)

data class CleanupState(
    val clusterId: String,
    val keepLabel: String,
    val duplicates: List<CleanupDuplicate>,
    val reminder: String
)

data class PreventionTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val enabled: Boolean
)

data class PreventionState(val tiles: List<PreventionTile>)

data class SettingsState(
    val scanDefault: String,
    val excludedFolders: List<String>,
    val cacheSizeMb: Int,
    val historyEntries: List<String>
)

interface PhotoCleanRepository {
    fun dashboard(): DashboardState
    fun scanConfig(): ScanConfigurationState
    fun scanProgress(): ScanProgressState
    fun cluster(): ClusterState
    fun compare(): CompareState
    fun cleanup(): CleanupState
    fun prevention(): PreventionState
    fun settings(): SettingsState
}

class MockPhotoCleanRepository : PhotoCleanRepository {
    override fun dashboard() = DashboardState(
        storageUsedGb = 58.0,
        storageTotalGb = 100.0,
        reclaimableGb = 8.4,
        badges = listOf("Trust-first", "WhatsApp hygiene"),
        lastScanStatus = "Metadata 68% - Similarity 40% - Camera Roll 2019"
    )

    override fun scanConfig() = ScanConfigurationState(
        rules = listOf(
            ScanRule("timestamp", "Same timestamp (+/- 2s)", "Great for burst shots"),
            ScanRule("resolution", "Same resolution", "Helps catch old backups"),
            ScanRule("filename", "Filename pattern", "Flags WhatsApp copies"),
            ScanRule("similarity", "Visual similarity (AI)", "Thumbnail AI detector", pro = true)
        ),
        similarityThreshold = 95,
        sourcePriority = "Camera > WhatsApp"
    )

    override fun scanProgress() = ScanProgressState(
        metadataProgress = 68,
        similarityProgress = 40,
        currentFolder = "Now scanning: 2019 / Camera Roll",
        etaMinutes = 2
    )

    override fun cluster() = ClusterState(
        id = "Group 12",
        matchPercent = 98,
        reason = "Same moment + WhatsApp copy",
        items = listOf(
            ClusterItem(
                id = "A",
                label = "Photo A",
                size = "3.8 MB",
                source = "Camera",
                isRecommended = true,
                qualityNote = "Sharpest + original colors",
                accentColor = 0xFFEFF6FF
            ),
            ClusterItem(
                id = "B",
                label = "Photo B",
                size = "1.2 MB",
                source = "WhatsApp",
                qualityNote = "Compressed share from family chat",
                accentColor = 0xFFF1F5F9
            ),
            ClusterItem(
                id = "C",
                label = "Photo C",
                size = "900 KB",
                source = "WhatsApp",
                qualityNote = "Forwarded version, low resolution",
                accentColor = 0xFFF1F5F9
            ),
            ClusterItem(
                id = "D",
                label = "Photo D",
                size = "900 KB",
                source = "Screenshot",
                qualityNote = "Screenshot of the same shot",
                accentColor = 0xFFFFF7ED
            )
        )
    )

    override fun compare() = CompareState(
        matchReason = "Same timestamp + face cluster + WhatsApp compression",
        keepCandidate = PreviewPhoto(
            id = "A",
            title = "Photo A",
            source = "Camera",
            size = "3.8 MB",
            resolution = "4032 x 3024",
            timestamp = "Mar 11, 2019 • 5:32 PM",
            qualityNotes = listOf("Crisp detail", "Original color profile", "Full EXIF data"),
            similarityScore = 98
        ),
        altCandidate = PreviewPhoto(
            id = "B",
            title = "Photo B",
            source = "WhatsApp",
            size = "1.2 MB",
            resolution = "1280 x 960",
            timestamp = "Mar 11, 2019 • 5:32 PM",
            qualityNotes = listOf("Compressed for sharing", "Colors slightly muted", "Metadata stripped"),
            similarityScore = 82
        ),
        suggestions = listOf(
            "WhatsApp copy detected – lowest fidelity",
            "Keep original and delete smaller derivatives",
            "Share cleanup summary with family group"
        )
    )

    override fun cleanup() = CleanupState(
        clusterId = "Group 12",
        keepLabel = "Photo A",
        duplicates = listOf(
            CleanupDuplicate(
                id = "B",
                label = "Photo B",
                source = "WhatsApp",
                size = "1.2 MB",
                linkText = "Open in Google Photos"
            ),
            CleanupDuplicate(
                id = "C",
                label = "Photo C",
                source = "WhatsApp",
                size = "900 KB",
                linkText = "Open in Google Photos"
            ),
            CleanupDuplicate(
                id = "D",
                label = "Photo D",
                source = "Screenshot",
                size = "900 KB",
                linkText = "Open in Google Photos"
            )
        ),
        reminder = "You delete inside Google Photos."
    )

    override fun prevention() = PreventionState(
        tiles = listOf(
            PreventionTile("whatsApp", "WhatsApp Auto-Backup", "Warn me if compressed copies appear", true),
            PreventionTile("archiveTips", "Archive Tips", "Short playbook for spring cleaning", false),
            PreventionTile("newUpload", "New Upload Monitor", "Alert me when duplicates surface", false),
            PreventionTile("familyHygiene", "Family Hygiene Tips", "Shareable guide", true)
        )
    )

    override fun settings() = SettingsState(
        scanDefault = "Camera + WhatsApp (AI enabled)",
        excludedFolders = listOf("Screenshots", "Downloads"),
        cacheSizeMb = 128,
        historyEntries = listOf("Group 12 - Cleaned 5d ago", "Group 8 - Cleaned 2w ago")
    )
}

class PhotoCleanUiState(
    repository: PhotoCleanRepository
) {
    val dashboardState = repository.dashboard()
    private val scanConfig = mutableStateOf(repository.scanConfig())
    val scanConfigState get() = scanConfig.value
    private val scanProgress = mutableStateOf(repository.scanProgress())
    val scanProgressState get() = scanProgress.value

    val clusterState = repository.cluster()
    val compareState = repository.compare()
    private val cleanup = mutableStateOf(repository.cleanup())
    val cleanupState get() = cleanup.value
    private val preventionTiles = mutableStateListOf(*repository.prevention().tiles.toTypedArray())
    val preventionState get() = PreventionState(preventionTiles)
    val settingsState = repository.settings()

    fun startScan() {
        scanProgress.value = scanProgress.value.copy(
            metadataProgress = 5,
            similarityProgress = 0,
            currentFolder = "Preparing metadata index...",
            isPaused = false
        )
    }

    fun pauseScan() {
        scanProgress.value = scanProgress.value.copy(isPaused = !scanProgress.value.isPaused)
    }

    fun cancelScan() {
        scanProgress.value = scanProgress.value.copy(
            metadataProgress = 0,
            similarityProgress = 0,
            currentFolder = "Scan stopped",
            isPaused = false
        )
    }

    fun toggleRule(ruleId: String) {
        val current = scanConfig.value
        scanConfig.value = current.copy(
            rules = current.rules.map { rule ->
                if (rule.id == ruleId) rule.copy(enabled = !rule.enabled) else rule
            }
        )
    }

    fun updateSimilarityThreshold(value: Int) {
        scanConfig.value = scanConfig.value.copy(similarityThreshold = value)
    }

    fun togglePrevention(id: String) {
        val index = preventionTiles.indexOfFirst { it.id == id }
        if (index >= 0) {
            val tile = preventionTiles[index]
            preventionTiles[index] = tile.copy(enabled = !tile.enabled)
        }
    }

    fun openCleanupLink(duplicateId: String) {
        val current = cleanup.value
        cleanup.value = current.copy(
            duplicates = current.duplicates.map { duplicate ->
                if (duplicate.id == duplicateId) duplicate.copy(opened = true) else duplicate
            }
        )
    }

    fun markCleanupComplete() {
        val current = cleanup.value
        cleanup.value = current.copy(
            reminder = "Cluster ${current.clusterId} cleaned. Export report from Settings when you're ready."
        )
    }
}
