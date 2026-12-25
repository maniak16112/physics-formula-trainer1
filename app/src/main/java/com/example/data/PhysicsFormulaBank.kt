package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object PhysicsFormulaBank {

    fun loadFromAssets(context: Context): List<FormulaItem> {
        val json = context.assets.open("formulas.json").bufferedReader().use { it.readText() }
        return parseJson(json)
    }

    fun parseJson(json: String): List<FormulaItem> {
        val array = JSONArray(json)
        val result = ArrayList<FormulaItem>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                FormulaItem(
                    id = obj.getString("id"),
                    grade = GradeLevel.fromCode(obj.getString("grade")),
                    topic = obj.getString("topic"),
                    title = obj.getString("title"),
                    question = obj.getString("question"),
                    options = obj.getStringList("options"),
                    correctFormula = obj.getString("correctFormula"),
                    builderTokens = obj.getStringList("builderTokens"),
                    distractorTokens = obj.getStringList("distractorTokens"),
                    siUnits = obj.getString("siUnits"),
                    explanation = obj.getString("explanation"),
                    commonMistake = obj.getString("commonMistake"),
                    example = obj.getString("example"),
                )
            )
        }
        return result
    }

    private fun JSONObject.getStringList(key: String): List<String> {
        val arr = getJSONArray(key)
        return List(arr.length()) { idx -> arr.getString(idx) }
    }
}
