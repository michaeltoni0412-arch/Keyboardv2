package com.cabinbear.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class CabinBearIMEService : InputMethodService() {

    private lateinit var rootView: View
    private lateinit var keysContainer: LinearLayout
    private lateinit var utilityDrawer: LinearLayout
    private lateinit var tvDrawerTitle: TextView
    private lateinit var drawerInputRow: LinearLayout
    private lateinit var tvDrawerQuery: TextView
    private lateinit var spinnerLang: Spinner
    private lateinit var btnDrawerGo: Button
    private lateinit var drawerListContainer: LinearLayout
    private lateinit var btnFontToolbar: Button

    private var isShifted = true
    private var isSymbols = false
    private var currentFont: GothicFontConverter.FontStyle = GothicFontConverter.builtInFonts[1]
    private var soundEnabled = true

    private var drawerMode = "NONE" // NONE, SEARCH, TRANSLATE, CLIPBOARD, VOICE, FONTS, CUSTOM_FONT
    private val drawerBuffer = StringBuilder()

    // Custom font creator state
    private var customFontName = ""

    private lateinit var soundPool: SoundPool
    private var thockSoundId: Int = 0
    private var spaceSoundId: Int = 0

    private val clipboardHistory = mutableListOf(
        "Cozy cabin bear vibes! 🐻🌲",
        "Welcome to my cabin!"
    )
    private lateinit var clipboardManager: ClipboardManager
    private var speechRecognizer: SpeechRecognizer? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val languages = listOf(
        "Spanish" to "es",
        "French" to "fr",
        "German" to "de",
        "Japanese" to "ja",
        "Korean" to "ko",
        "Arabic" to "ar",
        "Yoruba" to "yo",
        "Hausa" to "ha",
        "Igbo" to "ig"
    )

    override fun onCreate() {
        super.onCreate()
        initSounds()
        initClipboard()
    }

    private fun initSounds() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
        thockSoundId = soundPool.load(this, R.raw.cabin_thock, 1)
        spaceSoundId = soundPool.load(this, R.raw.cabin_space_thock, 1)
    }

    private fun initClipboard() {
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardManager.addPrimaryClipChangedListener {
            val clip = clipboardManager.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(this).toString()
                if (text.isNotBlank() && !clipboardHistory.contains(text)) {
                    clipboardHistory.add(0, text)
                    if (clipboardHistory.size > 15) {
                        clipboardHistory.removeAt(clipboardHistory.lastIndex)
                    }
                }
            }
        }
    }

    override fun onCreateInputView(): View {
        rootView = layoutInflater.inflate(R.layout.keyboard_cabin_bear, null)
        keysContainer = rootView.findViewById(R.id.keysContainer)
        utilityDrawer = rootView.findViewById(R.id.utilityDrawer)
        tvDrawerTitle = rootView.findViewById(R.id.tvDrawerTitle)
        drawerInputRow = rootView.findViewById(R.id.drawerInputRow)
        tvDrawerQuery = rootView.findViewById(R.id.tvDrawerQuery)
        spinnerLang = rootView.findViewById(R.id.spinnerLang)
        btnDrawerGo = rootView.findViewById(R.id.btnDrawerGo)
        drawerListContainer = rootView.findViewById(R.id.drawerListContainer)
        btnFontToolbar = rootView.findViewById(R.id.btnToolFont)

        setupToolbar()
        renderKeys()
        return rootView
    }

    private fun setupToolbar() {
        val btnSearch = rootView.findViewById<Button>(R.id.btnToolSearch)
        val btnTranslate = rootView.findViewById<Button>(R.id.btnToolTranslate)
        val btnClipboard = rootView.findViewById<Button>(R.id.btnToolClipboard)
        val btnSound = rootView.findViewById<Button>(R.id.btnToolSound)
        val btnVoice = rootView.findViewById<Button>(R.id.btnToolVoice)
        val btnCloseDrawer = rootView.findViewById<Button>(R.id.btnCloseDrawer)

        btnFontToolbar.text = "🎨 Fonts"

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            languages.map { it.first }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLang.adapter = adapter

        btnSearch.setOnClickListener {
            playThock(false)
            openDrawer("SEARCH")
        }

        btnTranslate.setOnClickListener {
            playThock(false)
            openDrawer("TRANSLATE")
        }

        btnClipboard.setOnClickListener {
            playThock(false)
            openDrawer("CLIPBOARD")
        }

        btnFontToolbar.setOnClickListener {
            playThock(false)
            openDrawer("FONTS")
        }

        btnSound.setOnClickListener {
            soundEnabled = !soundEnabled
            if (soundEnabled) playThock(false)
            btnSound.text = if (soundEnabled) "🎵 Thock: ON" else "🔇 Sound: OFF"
        }

        btnVoice.setOnClickListener {
            playThock(false)
            startVoiceTyping()
        }

        btnCloseDrawer.setOnClickListener {
            playThock(false)
            closeDrawer()
        }

        btnDrawerGo.setOnClickListener {
            playThock(false)
            val query = drawerBuffer.toString().trim()
            if (query.isEmpty()) return@setOnClickListener
            when (drawerMode) {
                "SEARCH" -> {
                    val url = "https://www.google.com/search?q=" + URLEncoder.encode(query, "UTF-8")
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(intent)
                    closeDrawer()
                }
                "TRANSLATE" -> {
                    val targetCode = languages[spinnerLang.selectedItemPosition].second
                    translateText(query, targetCode)
                }
                "CUSTOM_FONT_NAME" -> {
                    customFontName = query
                    drawerBuffer.clear()
                    tvDrawerQuery.text = ""
                    drawerMode = "CUSTOM_FONT_CHARS"
                    tvDrawerTitle.text = "✏️ Paste/Type 26 symbols for a–z (or 1 wrapper like ★a★):"
                    btnDrawerGo.text = "Save Font"
                }
                "CUSTOM_FONT_CHARS" -> {
                    buildAndSaveCustomFont(customFontName, query)
                }
            }
        }
    }

    private fun openDrawer(mode: String) {
        drawerMode = mode
        drawerBuffer.clear()
        tvDrawerQuery.text = ""
        drawerListContainer.removeAllViews()
        utilityDrawer.visibility = View.VISIBLE

        when (mode) {
            "SEARCH" -> {
                tvDrawerTitle.text = "🔍 Cabin Web Search (Type below & tap Search)"
                drawerInputRow.visibility = View.VISIBLE
                spinnerLang.visibility = View.GONE
                btnDrawerGo.text = "Search"
            }
            "TRANSLATE" -> {
                tvDrawerTitle.text = "🌐 Cabin Instant Translator"
                drawerInputRow.visibility = View.VISIBLE
                spinnerLang.visibility = View.VISIBLE
                btnDrawerGo.text = "Translate"
            }
            "CLIPBOARD" -> {
                tvDrawerTitle.text = "📋 Cabin Clipboard (Tap to Paste)"
                drawerInputRow.visibility = View.GONE
                populateClipboardList()
            }
            "FONTS" -> {
                tvDrawerTitle.text = "🎨 Choose Font or Create Your Own"
                drawerInputRow.visibility = View.GONE
                populateFontList()
            }
            "VOICE" -> {
                tvDrawerTitle.text = "🎤 Listening... Speak now!"
                drawerInputRow.visibility = View.GONE
            }
        }
    }

    private fun closeDrawer() {
        drawerMode = "NONE"
        drawerBuffer.clear()
        utilityDrawer.visibility = View.GONE
    }

    private fun populateFontList() {
        drawerListContainer.removeAllViews()

        val createBtn = Button(this).apply {
            this.text = "➕ Make Your Own Custom Font"
            isAllCaps = false
            setBackgroundResource(R.drawable.bg_key_wood)
            setTextColor(ContextCompat.getColor(context, R.color.cream_text))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 10
            layoutParams = params
            setOnClickListener {
                playThock(false)
                drawerMode = "CUSTOM_FONT_NAME"
                drawerBuffer.clear()
                tvDrawerQuery.text = ""
                drawerListContainer.removeAllViews()
                tvDrawerTitle.text = "✨ Step 1: Type a name for your custom font:"
                drawerInputRow.visibility = View.VISIBLE
                spinnerLang.visibility = View.GONE
                btnDrawerGo.text = "Next"
            }
        }
        drawerListContainer.addView(createBtn)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(135)
            )
        }
        val listLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val allFonts = GothicFontConverter.getAllFonts(this)
        for (font in allFonts) {
            val isSelected = font.id == currentFont.id
            val btn = Button(this).apply {
                this.text = if (isSelected) "✅ ${font.name}" else font.name
                isAllCaps = false
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_key_latte)
                setTextColor(ContextCompat.getColor(context, R.color.ink_espresso))
                setPadding(24, 10, 24, 10)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 6
                layoutParams = params
                setOnClickListener {
                    playThock(false)
                    currentFont = font
                    renderKeys()
                    closeDrawer()
                }
            }
            listLayout.addView(btn)
        }

        scroll.addView(listLayout)
        drawerListContainer.addView(scroll)
    }

    private fun buildAndSaveCustomFont(name: String, patternInput: String) {
        val codePoints = mutableListOf<String>()
        var i = 0
        while (i < patternInput.length) {
            val cp = patternInput.codePointAt(i)
            codePoints.add(String(Character.toChars(cp)))
            i += Character.charCount(cp)
        }

        val full52 = mutableListOf<String>()
        if (codePoints.size >= 52) {
            full52.addAll(codePoints.take(52))
        } else if (codePoints.size >= 26) {
            val lower = codePoints.take(26)
            full52.addAll(lower)
            full52.addAll(lower)
        } else {
            val sample = patternInput
            val markerIdx = sample.indexOfFirst { it.isLetter() }
            val prefix = if (markerIdx > 0) sample.substring(0, markerIdx) else sample
            val suffix = if (markerIdx != -1 && markerIdx + 1 < sample.length) {
                sample.substring(markerIdx + 1)
            } else {
                ""
            }
            for (ch in GothicFontConverter.normalChars) {
                full52.add("$prefix$ch$suffix")
            }
        }

        val saved = GothicFontConverter.saveCustomFont(this, name, full52)
        currentFont = saved
        renderKeys()
        closeDrawer()
    }

    private fun populateClipboardList() {
        drawerListContainer.removeAllViews()
        if (clipboardHistory.isEmpty()) {
            val emptyTv = TextView(this).apply {
                this.text = "Clipboard is empty. Copy text anywhere to save it here!"
                setTextColor(ContextCompat.getColor(context, R.color.key_latte_bg))
            }
            drawerListContainer.addView(emptyTv)
            return
        }
        for (item in clipboardHistory.take(6)) {
            val btn = Button(this).apply {
                this.text = item
                isAllCaps = false
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_key_latte)
                setTextColor(ContextCompat.getColor(context, R.color.ink_espresso))
                setPadding(24, 12, 24, 12)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 8
                layoutParams = params
                setOnClickListener {
                    playThock(false)
                    commitFinalText(item)
                    closeDrawer()
                }
            }
            drawerListContainer.addView(btn)
        }
    }

    private fun translateText(text: String, targetLang: String) {
        drawerListContainer.removeAllViews()
        val loadingTv = TextView(this).apply {
            this.text = "Translating..."
            setTextColor(ContextCompat.getColor(context, R.color.cream_text))
        }
        drawerListContainer.addView(loadingTv)

        executor.execute {
            try {
                val encoded = URLEncoder.encode(text, "UTF-8")
                val apiUrl =
                    "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded"
                val conn = URL(apiUrl).openConnection() as HttpURLConnection
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(response)
                val sentences = jsonArray.getJSONArray(0)
                val result = StringBuilder()
                for (i in 0 until sentences.length()) {
                    result.append(sentences.getJSONArray(i).getString(0))
                }
                val translated = result.toString()

                mainHandler.post {
                    drawerListContainer.removeAllViews()
                    val resBtn = Button(this).apply {
                        this.text = "✅ Tap to insert: $translated"
                        isAllCaps = false
                        setBackgroundResource(R.drawable.bg_key_latte)
                        setTextColor(ContextCompat.getColor(context, R.color.ink_espresso))
                        setOnClickListener {
                            playThock(false)
                            currentInputConnection?.commitText(translated, 1)
                            closeDrawer()
                        }
                    }
                    drawerListContainer.addView(resBtn)
                }
            } catch (e: Exception) {
                mainHandler.post {
                    loadingTv.text = "Translation failed (check internet connection)."
                }
            }
        }
    }

    private fun startVoiceTyping() {
        openDrawer("VOICE")
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            tvDrawerTitle.text = "🎤 Speech recognition not available on this device"
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                tvDrawerTitle.text = "🎤 Speak now..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                tvDrawerTitle.text = "🎤 Processing voice..."
            }
            override fun onError(error: Int) {
                tvDrawerTitle.text = "🎤 Couldn't hear you (Grant Mic permission in app)"
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    commitFinalText("$spoken ")
                }
                closeDrawer()
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    tvDrawerTitle.text = "🎤 \"$partial\""
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
    }

    private fun renderKeys() {
        keysContainer.removeAllViews()
        val rows = if (isSymbols) {
            listOf(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/"),
                listOf("=\\<", "*", "\"", "'", ":", ";", "!", "?", "DEL"),
                listOf("ABC", "🐻", "SPACE", ".", "ENTER")
            )
        } else {
            listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("SHIFT", "z", "x", "c", "v", "b", "n", "m", "DEL"),
                listOf("123", "🐻", "SPACE", ".", "ENTER")
            )
        }

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(5)
                }
            }

            for (rawKey in row) {
                val isSpecial = rawKey in listOf("SHIFT", "DEL", "123", "ABC", "ENTER", "🐻", "=\\<")
                val isSpace = rawKey == "SPACE"

                val keyText = when {
                    rawKey == "SHIFT" -> if (isShifted) "⬆" else "⇧"
                    rawKey == "DEL" -> "⌫"
                    rawKey == "ENTER" -> "↵"
                    rawKey == "SPACE" -> "🐾 ${GothicFontConverter.convert("Thock", currentFont)}"
                    isSpecial -> rawKey
                    else -> {
                        val cased = if (isShifted) rawKey.uppercase() else rawKey.lowercase()
                        GothicFontConverter.convert(cased, currentFont)
                    }
                }

                val weight = when {
                    isSpace -> 4.2f
                    rawKey in listOf("SHIFT", "DEL", "123", "ABC", "ENTER") -> 1.45f
                    else -> 1.0f
                }

                val keyBtn = Button(this).apply {
                    this.text = keyText
                    isAllCaps = false
                    typeface = Typeface.SERIF
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isSpace) 14f else 17f)
                    setPadding(0, 0, 0, 0)
                    minWidth = 0
                    minimumWidth = 0
                    setBackgroundResource(if (isSpecial) R.drawable.bg_key_wood else R.drawable.bg_key_latte)
                    setTextColor(
                        ContextCompat.getColor(
                            context,
                            if (isSpecial) R.color.cream_text else R.color.ink_espresso
                        )
                    )
                    layoutParams = LinearLayout.LayoutParams(0, dp(46), weight).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                    setOnClickListener {
                        handleKeyPress(rawKey)
                    }
                }
                rowLayout.addView(keyBtn)
            }
            keysContainer.addView(rowLayout)
        }
    }

    private fun handleKeyPress(rawKey: String) {
        playThock(rawKey == "SPACE")
        val isDrawerTyping = drawerMode in listOf(
            "SEARCH", "TRANSLATE", "CUSTOM_FONT_NAME", "CUSTOM_FONT_CHARS"
        )
        when (rawKey) {
            "SHIFT" -> {
                isShifted = !isShifted
                renderKeys()
            }
            "123", "ABC" -> {
                isSymbols = !isSymbols
                renderKeys()
            }
            "DEL" -> {
                if (isDrawerTyping) {
                    if (drawerBuffer.isNotEmpty()) {
                        drawerBuffer.deleteCharAt(drawerBuffer.length - 1)
                        tvDrawerQuery.text = drawerBuffer.toString()
                    }
                } else {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                }
            }
            "ENTER" -> {
                if (isDrawerTyping) {
                    btnDrawerGo.performClick()
                } else {
                    currentInputConnection?.sendKeyEvent(
                        KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                    )
                }
            }
            "SPACE" -> commitFinalText(" ")
            "🐻" -> commitFinalText("🐻🌲")
            else -> {
                val charToType = if (!isSymbols && isShifted) rawKey.uppercase() else rawKey
                commitFinalText(charToType)
                if (!isSymbols && isShifted) {
                    isShifted = false
                    renderKeys()
                }
            }
        }
    }

    private fun commitFinalText(rawText: String) {
        if (drawerMode in listOf("SEARCH", "TRANSLATE", "CUSTOM_FONT_NAME", "CUSTOM_FONT_CHARS")) {
            drawerBuffer.append(rawText)
            tvDrawerQuery.text = drawerBuffer.toString()
            return
        }
        val output = GothicFontConverter.convert(rawText, currentFont)
        currentInputConnection?.commitText(output, 1)
    }

    private fun playThock(isSpacebar: Boolean) {
        if (!soundEnabled) return
        val id = if (isSpacebar) spaceSoundId else thockSoundId
        val pitch = if (isSpacebar) 0.92f else (0.96f + (Math.random() * 0.08f).toFloat())
        soundPool.play(id, 0.95f, 0.95f, 1, 0, pitch)
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
        speechRecognizer?.destroy()
        executor.shutdown()
    }
}
