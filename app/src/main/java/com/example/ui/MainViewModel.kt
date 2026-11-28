package com.example.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.ime.NullKeyImeService
import com.example.model.KeyDensity
import com.example.model.KeyboardPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ImeSetupStatus(
    val isEnabledInSystem: Boolean = false,
    val isDefaultIme: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)

    val preferences: StateFlow<KeyboardPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = KeyboardPreferences()
        )

    private val _imeStatus = MutableStateFlow(ImeSetupStatus())
    val imeStatus: StateFlow<ImeSetupStatus> = _imeStatus.asStateFlow()

    private val _systemTestText = MutableStateFlow("")
    val systemTestText: StateFlow<String> = _systemTestText.asStateFlow()

    init {
        refreshImeStatus()
    }

    fun refreshImeStatus() {
        val context = getApplication<Application>().applicationContext
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val expectedComponent = ComponentName(context, NullKeyImeService::class.java)
        val expectedId = expectedComponent.flattenToShortString()

        val enabled = imm?.enabledInputMethodList?.any {
            it.packageName == context.packageName ||
                it.id == expectedId ||
                it.serviceName == NullKeyImeService::class.java.name
        } ?: false

        val defaultId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull()

        val isDefault = defaultId != null && (
            defaultId == expectedId ||
                defaultId == expectedComponent.flattenToString() ||
                defaultId.startsWith("${context.packageName}/")
            )

        _imeStatus.value = ImeSetupStatus(
            isEnabledInSystem = enabled,
            isDefaultIme = isDefault
        )
    }

    fun updateSystemTestText(value: String) {
        _systemTestText.value = value
    }

    fun clearSystemTestText() {
        _systemTestText.value = ""
    }

    fun setFlexMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setFlexMode(enabled) }
    }

    fun setMultiActionModifiers(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setMultiActionModifiers(enabled) }
    }

    fun setAutoCapitalization(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoCapitalization(enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticFeedback(enabled) }
    }

    fun setKeyPopups(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeyPopups(enabled) }
    }

    fun setShowNumberRow(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowNumberRow(enabled) }
    }

    fun setKeyDensity(density: KeyDensity) {
        viewModelScope.launch { preferencesRepository.setKeyDensity(density) }
    }
}
