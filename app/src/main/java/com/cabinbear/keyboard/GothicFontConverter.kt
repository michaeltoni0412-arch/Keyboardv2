package com.cabinbear.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object GothicFontConverter {
    const val normalChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"

    data class FontStyle(
        val id: String,
        val name: String,
        val chars: List<String>,
        val isCustom: Boolean = false
    )

    private fun wrapAlphabet(prefix: String, suffix: String): List<String> {
        return normalChars.map { "$prefix$it$suffix" }
    }

    private fun combineMarkAlphabet(mark: String): List<String> {
        return normalChars.map { "$it$mark" }
    }

    val builtInFonts = listOf(
        FontStyle(
            id = "normal",
            name = "Aa Normal",
            chars = normalChars.map { it.toString() }
        ),
        FontStyle(
            id = "gothic",
            name = "𝔊𝔬𝔱𝔥𝔦𝔠 (Cabin)",
            chars = listOf(
                "𝔄","𝔅","ℭ","𝔇","𝔈","𝔉","𝔊","ℌ","ℑ","𝔍","𝔎","𝔏","𝔐",
                "𝔑","𝔒","𝔓","𝔔","ℜ","𝔖","𝔗","𝔘","𝔙","𝔚","𝔛","𝔜","ℨ",
                "𝔞","𝔟","𝔠","𝔡","𝔢","𝔣","𝔤","𝔥","𝔦","𝔧","𝔨","𝔩","𝔪",
                "𝔫","𝔬","𝔭","𝔮","𝔯","𝔰","𝔱","𝔲","𝔳","𝔴","𝔵","𝔶","𝔷"
            )
        ),
        FontStyle(
            id = "bold_gothic",
            name = "𝕭𝖔𝖑𝖉 𝕲𝖔𝖙𝖍𝖎𝖈",
            chars = listOf(
                "𝕬","𝕭","𝕮","𝕯","𝕰","𝕱","𝕲","𝕳","𝕴","𝕵","𝕶","𝕷","𝕸",
                "𝕹","𝕺","𝕻","𝕼","𝕽","𝕾","𝕿","𝖀","𝖁","𝖂","𝖃","𝖄","𝖅",
                "𝖆","𝖇","𝖈","𝖉","𝖊","𝖋","𝖌","𝖍","𝖎","𝖏","𝖐","𝖑","𝖒",
                "𝖓","𝖔","𝖕","𝖖","𝖗","𝖘","𝖙","𝖚","𝖛","𝖜","𝖝","𝖞","𝖟"
            )
        ),
        FontStyle(
            id = "bold_serif",
            name = "𝐁𝐨𝐥𝐝 𝐒𝐞𝐫𝐢𝐟",
            chars = listOf(
                "𝐀","𝐁","𝐂","𝐃","𝐄","𝐅","𝐆","𝐇","𝐈","𝐉","𝐊","𝐋","𝐌",
                "𝐍","𝐎","𝐏","𝐐","𝐑","𝐒","𝐓","𝐔","𝐕","𝐖","𝐗","𝐘","𝐙",
                "𝐚","𝐛","𝐜","𝐝","𝐞","𝐟","𝐠","𝐡","𝐢","𝐣","𝐤","𝐥","𝐦",
                "𝐧","𝐨","𝐩","𝐪","𝐫","𝐬","𝐭","𝐮","𝐯","𝐰","𝐱","𝐲","𝐳"
            )
        ),
        FontStyle(
            id = "italic",
            name = "𝘐𝘵𝘢𝘭𝘪𝘤 𝘚𝘢𝘯𝘴",
            chars = listOf(
                "𝘈","𝘉","𝘊","𝘋","𝘌","𝘍","𝘎","𝘏","𝘐","𝘑","𝘒","𝘓","𝘔",
                "𝘕","𝘖","𝘗","𝘘","𝘙","𝘚","𝘛","𝘜","𝘝","𝘞","𝘟","𝘠","𝘡",
                "𝘢","𝘣","𝘤","𝘥","𝘦","𝘧","𝘨","𝘩","𝘪","𝘫","𝘬","𝘭","𝘮",
                "𝘯","𝘰","𝘱","𝘲","𝘳","𝘴","𝘵","𝘶","𝘷","𝘸","𝘹","𝘺","𝘻"
            )
        ),
        FontStyle(
            id = "bold_italic",
            name = "𝘽𝙤𝙡𝙙 𝙄𝙩𝙖𝙡𝙞𝙘",
            chars = listOf(
                "𝘼","𝘽","𝘾","𝘿","𝙀","𝙁","𝙂","𝙃","𝙄","𝙅","𝙆","𝙇","𝙈",
                "𝙉","𝙊","𝙋","𝙌","𝙍","𝙎","𝙏","𝙐","𝙑","𝙒","𝙓","𝙔","𝙕",
                "𝙖","𝙗","𝙘","𝙙","𝙚","𝙛","𝙜","𝙝","𝙞","𝙟","𝙠","𝙡","𝙢",
                "𝙣","𝙤","𝙥","𝙦","𝙧","𝙨","𝙩","𝙪","𝙫","𝙬","𝙭","𝙮","𝙯"
            )
        ),
        FontStyle(
            id = "script",
            name = "𝒞𝓊𝓇𝓈𝒾𝓋ℯ 𝒮𝒸𝓇𝒾𝓅𝓉",
            chars = listOf(
                "𝒜","ℬ","𝒞","𝒟","ℰ","ℱ","𝒢","ℋ","ℐ","𝒥","𝒦","ℒ","ℳ",
                "𝒩","𝒪","𝒫","𝒬","ℛ","𝒮","𝒯","𝒰","𝒱","𝒲","𝒳","𝒴","𝒵",
                "𝒶","𝒷","𝒸","𝒹","ℯ","𝒻","ℊ","𝒽","𝒾","𝒿","𝓀","𝓁","𝓂",
                "𝓃","ℴ","𝓅","𝓆","𝓇","𝓈","𝓉","𝓊","𝓋","𝓌","𝓍","𝓎","𝓏"
            )
        ),
        FontStyle(
            id = "bold_script",
            name = "𝓑𝓸𝓵𝓭 𝓒𝓾𝓻𝓼𝓲𝓿𝓮",
            chars = listOf(
                "𝓐","𝓑","𝓒","𝓓","𝓔","𝓕","𝓖","𝓗","𝓘","𝓙","𝓚","𝓛","𝓜",
                "𝓝","𝓞","𝓟","𝓠","𝓡","𝓢","𝓣","𝓤","𝓥","𝓦","𝓧","𝓨","𝓩",
                "𝓪","𝓫","𝓬","𝓭","𝓮","𝓯","𝓰","𝓱","𝓲","𝓳","𝓴","𝓵","𝓶",
                "𝓷","𝓸","𝓹","𝓺","𝓻","𝓼","𝓽","𝓾","𝓿","𝔀","𝔁","𝔂","𝔃"
            )
        ),
        FontStyle(
            id = "double",
            name = "𝔻𝕠𝕦𝕓𝕝𝕖 𝕊𝕥𝕣𝕦𝕔𝕜",
            chars = listOf(
                "𝔸","𝔹","ℂ","𝔻","𝔼","𝔽","𝔾","ℍ","𝕀","𝕁","𝕂","𝕃","𝕄",
                "ℕ","𝕆","ℙ","ℚ","ℝ","𝕊","𝕋","𝕌","𝕍","𝕎","𝕏","𝕐","ℤ",
                "𝕒","𝕓","𝕔","𝕕","𝕖","𝕗","𝕘","𝕙","𝕚","𝕛","𝕜","𝕝","𝕞",
                "𝕟","𝕠","𝕡","𝕢","𝕣","𝕤","𝕥","𝕦","𝕧","𝕨","𝕩","𝕪","𝕫"
            )
        ),
        FontStyle(
            id = "monospace",
            name = "𝙼𝚘𝚗𝚘𝚜𝚙𝚊𝚌𝚎",
            chars = listOf(
                "𝙰","𝙱","𝙲","𝙳","𝙴","𝙵","𝙶","𝙷","𝙸","𝙹","𝙺","𝙻","𝙼",
                "𝙽","𝙾","𝙿","𝚀","𝚁","𝚂","𝚃","𝚄","𝚅","𝚆","𝚇","𝚈","𝚉",
                "𝚊","𝚋","𝚌","𝚍","𝚎","𝚏","𝚐","𝚑","𝚒","𝚓","𝚔","𝚕","𝚖",
                "𝚗","𝚘","𝚙","𝚚","𝚛","𝚜","𝚝","𝚞","𝚟","𝚠","𝚡","𝚢","𝚣"
            )
        ),
        FontStyle(
            id = "wide",
            name = "Ｗｉｄｅ Ｖａｐｏｒ",
            chars = listOf(
                "Ａ","Ｂ","Ｃ","Ｄ","Ｅ","Ｆ","Ｇ","Ｈ","Ｉ","Ｊ","Ｋ","Ｌ","Ｍ",
                "Ｎ","Ｏ","Ｐ","Ｑ","Ｒ","Ｓ","Ｔ","Ｕ","Ｖ","Ｗ","Ｘ","Ｙ","Ｚ",
                "ａ","ｂ","ｃ","ｄ","ｅ","ｆ","ｇ","ｈ","ｉ","ｊ","ｋ","ｌ","ｍ",
                "ｎ","ｏ","ｐ","ｑ","ｒ","ｓ","ｔ","ｕ","ｖ","ｗ","ｘ","ｙ","ｚ"
            )
        ),
        FontStyle(
            id = "small_caps",
            name = "Sᴍᴀʟʟ Cᴀᴘs",
            chars = listOf(
                "A","B","C","D","E","F","G","H","I","J","K","L","M",
                "N","O","P","Q","R","S","T","U","V","W","X","Y","Z",
                "ᴀ","ʙ","ᴄ","ᴅ","ᴇ","ꜰ","ɢ","ʜ","ɪ","ᴊ","ᴋ","ʟ","ᴍ",
                "ɴ","ᴏ","ᴘ","ǫ","ʀ","ꜱ","ᴛ","ᴜ","ᴠ","ᴡ","x","ʏ","ᴢ"
            )
        ),
        FontStyle(
            id = "bubble",
            name = "Ⓑⓤⓑⓑⓛⓔ",
            chars = listOf(
                "Ⓐ","Ⓑ","Ⓒ","Ⓓ","Ⓔ","Ⓕ","Ⓖ","Ⓗ","Ⓘ","Ⓙ","Ⓚ","Ⓛ","Ⓜ",
                "Ⓝ","Ⓞ","Ⓟ","Ⓠ","Ⓡ","Ⓢ","Ⓣ","Ⓤ","Ⓥ","Ⓦ","Ⓧ","Ⓨ","Ⓩ",
                "ⓐ","ⓑ","ⓒ","ⓓ","ⓔ","ⓕ","ⓖ","ⓗ","ⓘ","ⓙ","ⓚ","ⓛ","ⓜ",
                "ⓝ","ⓞ","ⓟ","ⓠ","ⓡ","ⓢ","ⓣ","ⓤ","ⓥ","ⓦ","ⓧ","ⓨ","ⓩ"
            )
        ),
        FontStyle(
            id = "dark_bubble",
            name = "🅑🅛🅐🅒🅚 🅑🅤🅑🅑🅛🅔",
            chars = listOf(
                "🅐","🅑","🅒","🅓","🅔","🅕","🅖","🅗","🅘","🅙","🅚","🅛","🅜",
                "🅝","🅞","🅟","🅠","🅡","🅢","🅣","🅤","🅥","🅦","🅧","🅨","🅩",
                "🅐","🅑","🅒","🅓","🅔","🅕","🅖","🅗","🅘","🅙","🅚","🅛","🅜",
                "🅝","🅞","🅟","🅠","🅡","🅢","🅣","🅤","🅥","🅦","🅧","🅨","🅩"
            )
        ),
        FontStyle(
            id = "square",
            name = "🅂🅀🅄🄰🅁🄴",
            chars = listOf(
                "🄰","🄱","🄲","🄳","🄴","🄵","🄶","🄷","🄸","🄹","🄺","🄻","🄼",
                "🄽","🄾","🄿","🅀","🅁","🅂","🅃","🅄","🅅","🅆","🅇","🅈","🅉",
                "🄰","🄱","🄲","🄳","🄴","🄵","🄶","🄷","🄸","🄹","🄺","🄻","🄼",
                "🄽","🄾","🄿","🅀","🅁","🅂","🅃","🅄","🅅","🅆","🅇","🅈","🅉"
            )
        ),
        FontStyle(
            id = "dark_square",
            name = "🅱🅻🅰🅲🅺 🆂🆀🆄🅰🆁🅴",
            chars = listOf(
                "🅰","🅱","🅲","🅳","🅴","🅵","🅶","🅷","🅸","🅹","🅺","🅻","🅼",
                "🅽","🅾","🅿","🆀","🆁","🆂","🆃","🆄","🆅","🆆","🆇","🆈","🆉",
                "🅰","🅱","🅲","🅳","🅴","🅵","🅶","🅷","🅸","🅹","🅺","🅻","🅼",
                "🅽","🅾","🅿","🆀","🆁","🆂","🆃","🆄","🆅","🆆","🆇","🆈","🆉"
            )
        ),
        FontStyle(
            id = "upside_down",
            name = "uʍop ǝpısd∩",
            chars = listOf(
                "∀","ᗺ","Ɔ","ᗡ","Ǝ","Ⅎ","פ","H","I","ſ","ʞ","˥","W",
                "N","O","Ԁ","Ό","ᴚ","S","┴","∩","Λ","M","X","⅄","Z",
                "ɐ","q","ɔ","p","ǝ","ɟ","ƃ","ɥ","ı","ɾ","ʞ","l","ɯ",
                "u","o","d","b","ɹ","s","ʇ","n","ʌ","ʍ","x","ʎ","z"
            )
        ),
        FontStyle(
            id = "strikethrough",
            name = "S̶t̶r̶i̶k̶e̶t̶h̶r̶o̶u̶g̶h̶",
            chars = combineMarkAlphabet("\u0336")
        ),
        FontStyle(
            id = "underline",
            name = "U̲n̲d̲e̲r̲l̲i̲n̲e̲",
            chars = combineMarkAlphabet("\u0332")
        ),
        FontStyle(
            id = "bear_paw",
            name = "🐾B🐾e🐾a🐾r🐾",
            chars = wrapAlphabet("🐾", "")
        )
    )

    private const val PREFS_NAME = "cabin_bear_fonts"
    private const val KEY_CUSTOM_FONTS = "custom_fonts_json"

    fun getAllFonts(context: Context): List<FontStyle> {
        return builtInFonts + getCustomFonts(context)
    }

    fun getCustomFonts(context: Context): List<FontStyle> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOM_FONTS, "[]") ?: "[]"
        val list = mutableListOf<FontStyle>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val charsArr = obj.getJSONArray("chars")
                val chars = mutableListOf<String>()
                for (j in 0 until charsArr.length()) {
                    chars.add(charsArr.getString(j))
                }
                list.add(
                    FontStyle(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        chars = chars,
                        isCustom = true
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun saveCustomFont(context: Context, name: String, mappedAlphabet: List<String>): FontStyle {
        val existing = getCustomFonts(context).toMutableList()
        val newFont = FontStyle(
            id = "custom_${System.currentTimeMillis()}",
            name = name,
            chars = mappedAlphabet,
            isCustom = true
        )
        existing.add(newFont)
        val arr = JSONArray()
        for (font in existing) {
            val obj = JSONObject()
            obj.put("id", font.id)
            obj.put("name", font.name)
            val cArr = JSONArray()
            font.chars.forEach { cArr.put(it) }
            obj.put("chars", cArr)
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_FONTS, arr.toString())
            .apply()
        return newFont
    }

    fun convert(input: String, font: FontStyle): String {
        if (font.id == "normal" || font.chars.size < 52) return input
        val sb = StringBuilder()
        for (ch in input) {
            val idx = normalChars.indexOf(ch)
            if (idx != -1 && idx < font.chars.size) {
                sb.append(font.chars[idx])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
