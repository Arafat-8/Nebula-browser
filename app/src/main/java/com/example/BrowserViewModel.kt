package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WebViewAction { GO_BACK, GO_FORWARD, RELOAD }
enum class GridMode { SINGLE, SPLIT, QUAD }
enum class SearchEngine { GOOGLE, BING }

data class BrowserState(
    val isMenuOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isHistoryOpen: Boolean = false,
    val gridMode: GridMode = GridMode.SINGLE,
    val viewportWidthPercent: Float = 1.0f,
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val zoomLevel: Float = 1.0f,
    val isDesktopMode: Boolean = false,
    val isIncognito: Boolean = false,
    val activeSlotIndex: Int = 0,
    val isJavascriptEnabled: Boolean = true,
    val isCookiesEnabled: Boolean = true,
    val language: String = "English",
    val isAdBlockerEnabled: Boolean = true,
    val blockedCount: Int = 0,
    val isForceDarkModeEnabled: Boolean = false,
    val urls: List<String> = List(4) { "https://www.google.com" },
    val tabs: List<String> = listOf("https://www.google.com"),
    val activeTabIndex: Int = 0
)

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val historyDao = AppDatabase.getDatabase(application).historyDao()
    val history = historyDao.getAllHistory()

    private val _webViewActions = kotlinx.coroutines.flow.MutableSharedFlow<WebViewAction>()
    val webViewActions: kotlinx.coroutines.flow.SharedFlow<WebViewAction> = _webViewActions.asSharedFlow()

    private val _state = MutableStateFlow(BrowserState())
    val state: StateFlow<BrowserState> = _state.asStateFlow()

    private val prefs = application.getSharedPreferences("nebula_browser_prefs", android.content.Context.MODE_PRIVATE)

    private fun saveState() {
        val state = _state.value
        prefs.edit().apply {
            putString("gridMode", state.gridMode.name)
            putFloat("viewportWidthPercent", state.viewportWidthPercent)
            putString("searchEngine", state.searchEngine.name)
            putFloat("zoomLevel", state.zoomLevel)
            putBoolean("isDesktopMode", state.isDesktopMode)
            putBoolean("isIncognito", state.isIncognito)
            putInt("activeSlotIndex", state.activeSlotIndex)
            putBoolean("isJavascriptEnabled", state.isJavascriptEnabled)
            putBoolean("isCookiesEnabled", state.isCookiesEnabled)
            putString("language", state.language)
            putBoolean("isAdBlockerEnabled", state.isAdBlockerEnabled)
            putInt("blockedCount", state.blockedCount)
            putBoolean("isForceDarkModeEnabled", state.isForceDarkModeEnabled)
            putString("urls", state.urls.joinToString(","))
            putString("tabs", state.tabs.joinToString(","))
            putInt("activeTabIndex", state.activeTabIndex)
            apply()
        }
    }

    private fun loadState(): BrowserState {
        val gridModeStr = prefs.getString("gridMode", GridMode.SINGLE.name) ?: GridMode.SINGLE.name
        val gridMode = try { GridMode.valueOf(gridModeStr) } catch (e: Exception) { GridMode.SINGLE }
        val viewportWidthPercent = prefs.getFloat("viewportWidthPercent", 1.0f)
        val searchEngineStr = prefs.getString("searchEngine", SearchEngine.GOOGLE.name) ?: SearchEngine.GOOGLE.name
        val searchEngine = try { SearchEngine.valueOf(searchEngineStr) } catch (e: Exception) { SearchEngine.GOOGLE }
        val zoomLevel = prefs.getFloat("zoomLevel", 1.0f)
        val isDesktopMode = prefs.getBoolean("isDesktopMode", false)
        val isIncognito = prefs.getBoolean("isIncognito", false)
        val activeSlotIndex = prefs.getInt("activeSlotIndex", 0)
        val isJavascriptEnabled = prefs.getBoolean("isJavascriptEnabled", true)
        val isCookiesEnabled = prefs.getBoolean("isCookiesEnabled", true)
        val language = prefs.getString("language", "English") ?: "English"
        val isAdBlockerEnabled = prefs.getBoolean("isAdBlockerEnabled", true)
        val blockedCount = prefs.getInt("blockedCount", 0)
        val isForceDarkModeEnabled = prefs.getBoolean("isForceDarkModeEnabled", false)
        
        val defaultUrl = if (searchEngine == SearchEngine.GOOGLE) "https://www.google.com" else "https://www.bing.com"
        val urlsStr = prefs.getString("urls", null)
        val urls = if (urlsStr.isNullOrEmpty()) {
            List(4) { defaultUrl }
        } else {
            urlsStr.split(",").filter { it.isNotEmpty() }
        }
        val finalUrls = if (urls.size == 4) urls else List(4) { defaultUrl }
        
        val tabsStr = prefs.getString("tabs", null)
        val tabs = if (tabsStr.isNullOrEmpty()) {
            listOf(defaultUrl)
        } else {
            tabsStr.split(",").filter { it.isNotEmpty() }
        }
        val finalTabs = if (tabs.isNotEmpty()) tabs else listOf(defaultUrl)
        
        val activeTabIndex = prefs.getInt("activeTabIndex", 0)
        
        return BrowserState(
            isMenuOpen = false,
            isSettingsOpen = false,
            isHistoryOpen = false,
            gridMode = gridMode,
            viewportWidthPercent = viewportWidthPercent,
            searchEngine = searchEngine,
            zoomLevel = zoomLevel,
            isDesktopMode = isDesktopMode,
            isIncognito = isIncognito,
            activeSlotIndex = activeSlotIndex,
            isJavascriptEnabled = isJavascriptEnabled,
            isCookiesEnabled = isCookiesEnabled,
            language = language,
            isAdBlockerEnabled = isAdBlockerEnabled,
            blockedCount = blockedCount,
            isForceDarkModeEnabled = isForceDarkModeEnabled,
            urls = finalUrls,
            tabs = finalTabs,
            activeTabIndex = activeTabIndex.coerceIn(0, finalTabs.size - 1)
        )
    }

    init {
        _state.value = loadState()
        viewModelScope.launch {
            _state.collect {
                saveState()
            }
        }
    }

    fun toggleMenu() {
        _state.update { it.copy(isMenuOpen = !it.isMenuOpen, isSettingsOpen = false, isHistoryOpen = false) }
    }
    
    fun toggleSettings() {
        _state.update { it.copy(isSettingsOpen = !it.isSettingsOpen) }
    }

    fun toggleHistory() {
        _state.update { it.copy(isHistoryOpen = !it.isHistoryOpen, isMenuOpen = false) }
    }

    fun setGridMode(mode: GridMode) {
        _state.update { it.copy(gridMode = mode, isMenuOpen = false) }
    }

    fun setViewportWidth(percent: Float) {
        _state.update { it.copy(viewportWidthPercent = percent) }
    }

    fun setSearchEngine(engine: SearchEngine) {
        _state.update { 
            it.copy(searchEngine = engine) 
        }
        updateUrlsBasedOnEngine(engine)
    }

    private fun updateUrlsBasedOnEngine(engine: SearchEngine) {
        val defaultUrl = if (engine == SearchEngine.GOOGLE) "https://www.google.com" else "https://www.bing.com"
        _state.update { it.copy(
            urls = List(4) { defaultUrl },
            tabs = listOf(defaultUrl),
            activeTabIndex = 0
        ) }
    }

    fun setZoom(zoom: Float) {
        _state.update { it.copy(zoomLevel = zoom.coerceIn(0.5f, 2.0f)) }
    }
    
    fun setJavascriptEnabled(enabled: Boolean) {
        _state.update { it.copy(isJavascriptEnabled = enabled) }
    }

    fun setCookiesEnabled(enabled: Boolean) {
        _state.update { it.copy(isCookiesEnabled = enabled) }
    }

    fun setAdBlockerEnabled(enabled: Boolean) {
        _state.update { it.copy(isAdBlockerEnabled = enabled) }
        dispatchWebViewAction(WebViewAction.RELOAD)
    }

    fun incrementBlockedCount() {
        _state.update { it.copy(blockedCount = it.blockedCount + 1) }
    }

    fun setForceDarkModeEnabled(enabled: Boolean) {
        _state.update { it.copy(isForceDarkModeEnabled = enabled) }
        dispatchWebViewAction(WebViewAction.RELOAD)
    }

    fun setLanguage(lang: String) {
        _state.update { it.copy(language = lang) }
    }
    
    fun setActiveSlot(index: Int) {
        _state.update { it.copy(activeSlotIndex = index) }
    }

    fun clearData() {
        viewModelScope.launch(Dispatchers.IO) {
            historyDao.clearHistory()
        }
    }

    fun newChromeTab() {
        _state.update { currentState ->
            val defaultUrl = if (currentState.searchEngine == SearchEngine.GOOGLE) "https://www.google.com" else "https://www.bing.com"
            val newTabs = currentState.tabs + defaultUrl
            currentState.copy(
                tabs = newTabs,
                activeTabIndex = newTabs.size - 1,
                isMenuOpen = false
            )
        }
    }

    fun closeChromeTab(index: Int) {
        _state.update { currentState ->
            if (currentState.tabs.size <= 1) {
                val defaultUrl = if (currentState.searchEngine == SearchEngine.GOOGLE) "https://www.google.com" else "https://www.bing.com"
                currentState.copy(
                    tabs = listOf(defaultUrl),
                    activeTabIndex = 0
                )
            } else {
                val newTabs = currentState.tabs.toMutableList()
                newTabs.removeAt(index)
                val newActiveIndex = if (currentState.activeTabIndex >= newTabs.size) {
                    newTabs.size - 1
                } else if (currentState.activeTabIndex > index) {
                    currentState.activeTabIndex - 1
                } else {
                    currentState.activeTabIndex
                }
                currentState.copy(
                    tabs = newTabs,
                    activeTabIndex = newActiveIndex
                )
            }
        }
    }

    fun selectChromeTab(index: Int) {
        _state.update { currentState ->
            currentState.copy(
                activeTabIndex = index.coerceIn(0, currentState.tabs.size - 1)
            )
        }
    }

    fun updateTabUrl(index: Int, newUrl: String) {
        _state.update { currentState ->
            val newTabs = currentState.tabs.toMutableList()
            if (index in newTabs.indices) {
                newTabs[index] = newUrl
            }
            currentState.copy(tabs = newTabs)
        }
    }

    fun newTab() {
        if (_state.value.gridMode == GridMode.SINGLE) {
            newChromeTab()
            return
        }
        _state.update { currentState ->
            var newGridMode = currentState.gridMode
            var slotToUse = currentState.activeSlotIndex

            if (currentState.gridMode == GridMode.SINGLE) {
                newGridMode = GridMode.SPLIT
                slotToUse = 1
            } else if (currentState.gridMode == GridMode.SPLIT) {
                if (currentState.activeSlotIndex < 2) {
                    newGridMode = GridMode.QUAD
                    slotToUse = if (currentState.activeSlotIndex == 0) 1 else 0
                } else {
                    newGridMode = GridMode.QUAD
                    slotToUse = if (currentState.activeSlotIndex == 2) 3 else 2
                }
            }

            val defaultUrl = if (currentState.searchEngine == SearchEngine.GOOGLE) "https://www.google.com" else "https://www.bing.com"
            val newUrls = currentState.urls.toMutableList()
            newUrls[slotToUse] = defaultUrl

            currentState.copy(
                gridMode = newGridMode,
                activeSlotIndex = slotToUse,
                urls = newUrls,
                isMenuOpen = false
            )
        }
    }

    fun toggleDesktopMode() {
        _state.update { it.copy(isDesktopMode = !it.isDesktopMode, isMenuOpen = false) }
    }

    fun toggleIncognito() {
        _state.update { it.copy(isIncognito = !it.isIncognito, isMenuOpen = false) }
    }

    fun loadUrl(slotIndex: Int, urlOrQuery: String) {
        viewModelScope.launch(Dispatchers.Default) {
            val queryUrl = if (urlOrQuery.startsWith("http://") || urlOrQuery.startsWith("https://")) {
                urlOrQuery
            } else if (urlOrQuery.contains(".") && !urlOrQuery.contains(" ")) {
                "https://$urlOrQuery"
            } else {
                val engineUrl = if (_state.value.searchEngine == SearchEngine.GOOGLE) "https://www.google.com/search?q=" else "https://www.bing.com/search?q="
                engineUrl + urlOrQuery.replace(" ", "+")
            }
            
            _state.update { currentState ->
                val newUrls = currentState.urls.toMutableList()
                when (currentState.gridMode) {
                    GridMode.SINGLE -> {
                        for (i in 0..3) newUrls[i] = queryUrl
                    }
                    GridMode.SPLIT -> {
                         if (slotIndex < 2) {
                             newUrls[0] = queryUrl
                             newUrls[1] = queryUrl
                         } else {
                             newUrls[2] = queryUrl
                             newUrls[3] = queryUrl
                         }
                    }
                    GridMode.QUAD -> {
                        newUrls[slotIndex] = queryUrl
                    }
                }
                
                val newTabs = currentState.tabs.toMutableList()
                if (currentState.activeTabIndex in newTabs.indices) {
                    newTabs[currentState.activeTabIndex] = queryUrl
                }
                
                currentState.copy(urls = newUrls, tabs = newTabs, isMenuOpen = false)
            }
        }
    }
    
    fun globalSearch(query: String) {
        loadUrl(0, query) 
    }

    fun addHistoryEntry(url: String, title: String) {
        if (!state.value.isIncognito) {
            viewModelScope.launch(Dispatchers.IO) {
                historyDao.insert(HistoryEntry(timestamp = System.currentTimeMillis(), url = url, title = title))
            }
        }
    }

    fun dispatchWebViewAction(action: WebViewAction) {
        viewModelScope.launch {
            _webViewActions.emit(action)
        }
    }
}
