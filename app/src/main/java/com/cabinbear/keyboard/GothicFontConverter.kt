package com.cabinbear.keyboard

object GothicFontConverter {
    private val normalChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
    private val gothicChars = listOf(
        "𝔄","𝔅","ℭ","𝔇","𝔈","𝔉","𝔊","ℌ","ℑ","𝔍","𝔎","𝔏","𝔐",
        "𝔑","𝔒","𝔓","𝔔","ℜ","𝔖","𝔗","𝔘","𝔙","𝔚","𝔛","𝔜","ℨ",
        "𝔞","𝔟","𝔠","𝔡","𝔢","𝔣","𝔤","𝔥","𝔦","𝔧","𝔨","𝔩","𝔪",
        "𝔫","𝔬","𝔭","𝔮","𝔯","𝔰","𝔱","𝔲","𝔳","𝔴","𝔵","𝔶","𝔷"
    )

    fun toGothic(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            val idx = normalChars.indexOf(ch)
            if (idx != -1) {
                sb.append(gothicChars[idx])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
