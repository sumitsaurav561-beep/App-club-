package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudCustomizationRepository
import com.example.data.InstalledAppsRepository
import com.example.data.StudioPreferences
import com.example.data.StudioPreferencesRepository
import com.example.engine.IconBitmapRenderer
import com.example.engine.ShortcutPinner
import com.example.model.AppCustomization
import com.example.model.CuratedStyleTemplate
import com.example.model.IconFrame
import com.example.model.IconPack
import com.example.model.IconShape
import com.example.model.IconSourceType
import com.example.model.InstalledApp
import com.example.model.StudioPreset
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppsFilter(val label: String) {
    ALL("All Apps"),
    CUSTOMIZED("Styled"),
    UNSTYLED("Original")
}

sealed interface CloudStreamState<out T> {
    data object Loading : CloudStreamState<Nothing>
    data class Success<T>(val data: T) : CloudStreamState<T>
    data class Error(val message: String) : CloudStreamState<Nothing>
}

data class StudioDraftState(
    val targetApp: InstalledApp,
    val draft: AppCustomization,
    val knownExistingInCloud: Boolean,
    val saving: Boolean = false,
    val encodingPhoto: Boolean = false
)

class IconCraftViewModel(
    private val cloudRepository: CloudCustomizationRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val prefsRepository: StudioPreferencesRepository,
    val currentUserId: String
) : ViewModel() {

    private val _rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _loadingApps = MutableStateFlow(true)
    val loadingApps: StateFlow<Boolean> = _loadingApps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow(AppsFilter.ALL)
    val selectedFilter: StateFlow<AppsFilter> = _selectedFilter.asStateFlow()

    private val _editorState = MutableStateFlow<StudioDraftState?>(null)
    val editorState: StateFlow<StudioDraftState?> = _editorState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val preferences: StateFlow<StudioPreferences> = prefsRepository.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = StudioPreferences()
    )

    val customizationsState: StateFlow<CloudStreamState<List<AppCustomization>>> =
        cloudRepository.observeCustomizations(currentUserId)
            .map<List<AppCustomization>, CloudStreamState<List<AppCustomization>>> { list ->
                CloudStreamState.Success(list)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing customizations", root)
                emit(CloudStreamState.Error(root.localizedMessage ?: "Cloud sync unavailable"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CloudStreamState.Loading
            )

    val presetsState: StateFlow<CloudStreamState<List<StudioPreset>>> =
        cloudRepository.observePresets(currentUserId)
            .map<List<StudioPreset>, CloudStreamState<List<StudioPreset>>> { list ->
                CloudStreamState.Success(list)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing presets", root)
                emit(CloudStreamState.Error(root.localizedMessage ?: "Could not load saved presets"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CloudStreamState.Loading
            )

    val mergedInstalledApps: StateFlow<List<InstalledApp>> = combine(
        _rawInstalledApps,
        customizationsState
    ) { apps, cloudState ->
        val customByPkg = when (cloudState) {
            is CloudStreamState.Success -> cloudState.data.associateBy { it.packageName }
            else -> emptyMap()
        }
        apps.map { app ->
            app.copy(customization = customByPkg[app.packageName])
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    val filteredApps: StateFlow<List<InstalledApp>> = combine(
        mergedInstalledApps,
        _searchQuery,
        _selectedFilter
    ) { apps, query, filter ->
        val q = query.trim().lowercase()
        apps.filter { app ->
            val matchesFilter = when (filter) {
                AppsFilter.ALL -> true
                AppsFilter.CUSTOMIZED -> app.hasCustomization
                AppsFilter.UNSTYLED -> !app.hasCustomization
            }
            val matchesQuery = q.isEmpty() ||
                app.displayLabel.lowercase().contains(q) ||
                app.originalLabel.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _loadingApps.value = true
            val loaded = installedAppsRepository.loadLaunchableApps()
            _rawInstalledApps.value = loaded
            _loadingApps.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: AppsFilter) {
        _selectedFilter.value = filter
    }

    fun completeSetupChecklist() {
        viewModelScope.launch {
            prefsRepository.setSetupCompleted(true)
        }
    }

    fun reopenSetupChecklist() {
        viewModelScope.launch {
            prefsRepository.setSetupCompleted(false)
        }
    }

    fun toggleDirectLaunchMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDirectLaunchMode(enabled)
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun openStudioForApp(app: InstalledApp, template: CuratedStyleTemplate? = null, preset: StudioPreset? = null) {
        val existing = app.customization
        val initialDraft = when {
            template != null -> AppCustomization(
                userId = currentUserId,
                packageName = app.packageName,
                customLabel = existing?.customLabel?.ifBlank { app.originalLabel } ?: app.originalLabel.take(40),
                packId = template.pack.id,
                sourceType = IconSourceType.GLYPH.id,
                glyphId = template.sampleGlyphId,
                monogramText = app.originalLabel.take(2).uppercase(),
                photoBase64 = null,
                shapeId = template.shape.id,
                frameId = template.frame.id,
                bgStartColor = template.bgStartColor,
                bgEndColor = template.bgEndColor,
                foregroundTint = template.foregroundTint,
                iconScale = template.iconScale
            )
            preset != null -> AppCustomization(
                userId = currentUserId,
                packageName = app.packageName,
                customLabel = existing?.customLabel?.ifBlank { app.originalLabel } ?: app.originalLabel.take(40),
                packId = preset.packId,
                sourceType = existing?.sourceType ?: IconSourceType.ORIGINAL.id,
                glyphId = existing?.glyphId ?: "spark",
                monogramText = existing?.monogramText ?: app.originalLabel.take(2).uppercase(),
                photoBase64 = existing?.photoBase64,
                shapeId = preset.shapeId,
                frameId = preset.frameId,
                bgStartColor = preset.bgStartColor,
                bgEndColor = preset.bgEndColor,
                foregroundTint = preset.foregroundTint,
                iconScale = preset.iconScale
            )
            existing != null -> existing
            else -> AppCustomization(
                userId = currentUserId,
                packageName = app.packageName,
                customLabel = app.originalLabel.take(40),
                packId = IconPack.NEON.id,
                sourceType = IconSourceType.ORIGINAL.id,
                glyphId = "spark",
                monogramText = app.originalLabel.take(2).uppercase(),
                photoBase64 = null,
                shapeId = IconShape.SQUIRCLE.id,
                frameId = IconFrame.NEON_GLOW.id,
                bgStartColor = 0xFF6C3BFFL,
                bgEndColor = 0xFFFF3E8AL,
                foregroundTint = 0x00000000L,
                iconScale = 0.78
            )
        }

        _editorState.value = StudioDraftState(
            targetApp = app,
            draft = initialDraft,
            knownExistingInCloud = existing != null
        )
    }

    fun closeStudio() {
        _editorState.value = null
    }

    fun updateDraft(transform: (AppCustomization) -> AppCustomization) {
        _editorState.update { state ->
            state?.copy(draft = transform(state.draft))
        }
    }

    fun applyTemplateToDraft(template: CuratedStyleTemplate) {
        updateDraft { current ->
            val keepPhoto = current.sourceType == IconSourceType.PHOTO.id && !current.photoBase64.isNullOrBlank()
            val keepOriginal = current.sourceType == IconSourceType.ORIGINAL.id
            current.copy(
                packId = template.pack.id,
                shapeId = template.shape.id,
                frameId = template.frame.id,
                bgStartColor = template.bgStartColor,
                bgEndColor = template.bgEndColor,
                foregroundTint = if (keepOriginal) 0x00000000L else template.foregroundTint,
                glyphId = if (current.glyphId.isBlank()) template.sampleGlyphId else current.glyphId,
                sourceType = when {
                    keepPhoto -> IconSourceType.PHOTO.id
                    keepOriginal -> IconSourceType.ORIGINAL.id
                    else -> current.sourceType
                },
                iconScale = template.iconScale
            )
        }
    }

    fun handlePhotoPicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            _editorState.update { it?.copy(encodingPhoto = true) }
            val encoded = withContext(Dispatchers.IO) {
                IconBitmapRenderer.encodeUriToPhotoBase64(context, uri)
            }
            if (encoded != null) {
                _editorState.update { state ->
                    state?.copy(
                        encodingPhoto = false,
                        draft = state.draft.copy(
                            sourceType = IconSourceType.PHOTO.id,
                            photoBase64 = encoded
                        )
                    )
                }
            } else {
                _editorState.update { it?.copy(encodingPhoto = false) }
                postMessage("Could not process that image. Please try another photo.")
            }
        }
    }

    fun saveStudioDesign(context: Context, pinToHomeScreen: Boolean) {
        val current = _editorState.value ?: return
        val trimmedLabel = current.draft.customLabel.trim().ifBlank { current.targetApp.originalLabel }.take(40)
        val sanitized = current.draft.copy(
            userId = currentUserId,
            customLabel = trimmedLabel
        )

        viewModelScope.launch {
            _editorState.update { it?.copy(saving = true) }
            val result = cloudRepository.saveCustomization(
                userId = currentUserId,
                customization = sanitized,
                knownExisting = current.knownExistingInCloud
            )
            result.fold(
                onSuccess = {
                    if (pinToHomeScreen) {
                        val rendered = withContext(Dispatchers.Default) {
                            IconBitmapRenderer.render(sanitized, current.targetApp.originalIcon, 256)
                        }
                        val pinned = ShortcutPinner.pinCustomAppShortcut(
                            context = context,
                            packageName = current.targetApp.packageName,
                            label = sanitized.customLabel,
                            iconBitmap = rendered
                        )
                        _editorState.value = null
                        if (pinned) {
                            postMessage("Saved & sent '${sanitized.customLabel}' to your Home Screen!")
                        } else {
                            postMessage("Saved to Styled Drawer & Cloud! Your launcher does not support auto-pinning.")
                        }
                    } else {
                        _editorState.value = null
                        postMessage("Saved '${sanitized.customLabel}' to Styled Drawer & Cloud Sync!")
                    }
                },
                onFailure = { err ->
                    _editorState.update { it?.copy(saving = false) }
                    postMessage("Could not save icon: ${err.localizedMessage ?: "Sync error"}")
                }
            )
        }
    }

    fun quickPinApp(context: Context, app: InstalledApp) {
        val custom = app.customization
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                if (custom != null) {
                    IconBitmapRenderer.render(custom, app.originalIcon, 256)
                } else {
                    app.originalIcon
                }
            }
            if (bitmap == null) {
                postMessage("Unable to prepare icon for ${app.displayLabel}")
                return@launch
            }
            val ok = ShortcutPinner.pinCustomAppShortcut(
                context = context,
                packageName = app.packageName,
                label = app.displayLabel,
                iconBitmap = bitmap
            )
            postMessage(
                if (ok) "Sent '${app.displayLabel}' shortcut to Home Screen!"
                else "Launcher did not accept pinned shortcut."
            )
        }
    }

    fun resetAppCustomization(app: InstalledApp) {
        viewModelScope.launch {
            val result = cloudRepository.deleteCustomization(currentUserId, app.packageName)
            result.fold(
                onSuccess = { postMessage("Reset ${app.originalLabel} to original icon") },
                onFailure = { err -> postMessage("Could not reset: ${err.localizedMessage ?: "Error"}") }
            )
        }
    }

    fun saveCurrentDraftAsPreset(presetName: String) {
        val current = _editorState.value ?: return
        val safeName = presetName.trim().take(40)
        if (safeName.isBlank()) {
            postMessage("Enter a preset name first.")
            return
        }
        val d = current.draft
        val preset = StudioPreset(
            userId = currentUserId,
            name = safeName,
            packId = d.packId,
            shapeId = d.shapeId,
            frameId = d.frameId,
            bgStartColor = d.bgStartColor,
            bgEndColor = d.bgEndColor,
            foregroundTint = d.foregroundTint,
            iconScale = d.iconScale
        )
        viewModelScope.launch {
            val res = cloudRepository.savePreset(currentUserId, preset)
            res.fold(
                onSuccess = { postMessage("Saved '$safeName' to your Cloud Style Presets!") },
                onFailure = { err -> postMessage("Failed to save preset: ${err.localizedMessage ?: "Error"}") }
            )
        }
    }

    fun deletePreset(preset: StudioPreset) {
        if (preset.id.isBlank()) return
        viewModelScope.launch {
            val res = cloudRepository.deletePreset(currentUserId, preset.id)
            res.fold(
                onSuccess = { postMessage("Deleted preset '${preset.name}'") },
                onFailure = { err -> postMessage("Failed to delete preset: ${err.localizedMessage ?: "Error"}") }
            )
        }
    }

    private companion object {
        const val TAG = "IconCraftVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
