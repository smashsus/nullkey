package com.example.ime

import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.PreferencesRepository
import com.example.keyboard.ImeKeyDispatcher
import com.example.keyboard.KeyboardController
import com.example.keyboard.NullKeyKeyboard
import com.example.model.KeyboardPreferences
import com.example.ui.theme.NullKeyTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * System-wide offline Android IME service replacing Gboard.
 * Strictly no word learning, no typing history, no network access, and no disk logging.
 */
class NullKeyImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var controller: KeyboardController
    private val latestPreferences = MutableStateFlow(KeyboardPreferences())
    private var autoCapAllowedForCurrentEditor = true

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        preferencesRepository = PreferencesRepository(applicationContext)
        val dispatcher = ImeKeyDispatcher(
            inputConnectionProvider = { currentInputConnection },
            editorInfoProvider = { currentInputEditorInfo },
            switchImeAction = { switchToNextInputMethod(false) }
        )
        controller = KeyboardController(
            dispatcher = dispatcher,
            onToggleFlexMode = {
                val next = !latestPreferences.value.flexMode
                controller.onFlexModeChanged(next)
                serviceScope.launch { preferencesRepository.setFlexMode(next) }
            },
            onToggleMultiAction = {
                val next = !latestPreferences.value.multiActionModifiers
                serviceScope.launch { preferencesRepository.setMultiActionModifiers(next) }
            }
        )

        serviceScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                latestPreferences.value = prefs
                controller.onFlexModeChanged(prefs.flexMode)
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // Never obscure host apps in fullscreen mode when acting as Gboard replacement
        return false
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        val offerImeSwitch = shouldOfferSwitchingToNextInputMethod()

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@NullKeyImeService)
            setViewTreeViewModelStoreOwner(this@NullKeyImeService)
            setViewTreeSavedStateRegistryOwner(this@NullKeyImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val prefs by latestPreferences.collectAsState()
                val uiState by controller.uiState.collectAsState()

                NullKeyTheme {
                    NullKeyKeyboard(
                        uiState = uiState,
                        preferences = prefs,
                        onKeyAction = { action, isLongPress ->
                            controller.onKeyPressed(
                                action = action,
                                isLongPress = isLongPress,
                                multiActionToggle = prefs.multiActionModifiers,
                                autoCapEnabled = prefs.autoCapitalization && autoCapAllowedForCurrentEditor
                            )
                        },
                        showImeSwitchKey = offerImeSwitch,
                        applyNavigationBarPadding = true
                    )
                }
            }
        }
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        autoCapAllowedForCurrentEditor = shouldAutoCapForEditor(editorInfo)
        val autoCapActive = latestPreferences.value.autoCapitalization && autoCapAllowedForCurrentEditor

        if (!restarting) {
            controller.resetModifiersAndLayer()
        }

        val beforeCursor = currentInputConnection?.getTextBeforeCursor(3, 0)?.toString()
        val atSentenceStart = beforeCursor.isNullOrEmpty() ||
            beforeCursor.endsWith("\n") ||
            beforeCursor.endsWith(". ") ||
            beforeCursor.endsWith("! ") ||
            beforeCursor.endsWith("? ")

        controller.syncSentenceState(
            expectingCap = atSentenceStart,
            autoCapEnabled = autoCapActive
        )
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        controller.resetModifiersAndLayer()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onFinishInput() {
        super.onFinishInput()
        controller.resetModifiersAndLayer()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun shouldAutoCapForEditor(editorInfo: EditorInfo?): Boolean {
        if (editorInfo == null) return true
        val inputType = editorInfo.inputType
        if (inputType == InputType.TYPE_NULL) return false
        val typeClass = inputType and InputType.TYPE_MASK_CLASS
        if (typeClass != InputType.TYPE_CLASS_TEXT) return false
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (variation) {
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI -> false
            else -> true
        }
    }
}
