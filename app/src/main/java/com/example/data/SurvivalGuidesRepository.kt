package com.example.data

import android.content.Context
import org.json.JSONObject

data class SurvivalPhrase(
    val id: String,
    val role: String,       // YOU, STAFF, SIGN, INFO
    val korean: String,
    val nepali: String,
    val english: String,
    val tip: String = ""
)

data class SurvivalScenario(
    val id: String,
    val title: String,
    val nepaliTitle: String,
    val items: List<SurvivalPhrase>
)

data class SurvivalGuideCategory(
    val id: String,
    val index: Int,
    val badge: String,
    val title: String,
    val nepaliTitle: String,
    val subtitle: String,
    val scenarios: List<SurvivalScenario>
) {
    val totalItems: Int get() = scenarios.sumOf { it.items.size }
}

object SurvivalGuidesRepository {

    private val orderedAssetFiles = listOf(
        "hospital_pharmacy.json",
        "bank_phone.json",
        "workplace_eps.json",
        "ordering_delivery.json",
        "transport_directions.json",
        "housing_utilities.json",
        "immigration_office.json",
        "shopping_convenience.json",
        "restaurant_cafe.json",
        "emergency_safety.json",
        "telecom_internet.json",
        "driving_car_bike.json",
        "tools_construction_eps.json",
        "daily_social.json"
    )

    @Volatile
    private var cached: List<SurvivalGuideCategory>? = null

    fun loadCategories(context: Context): List<SurvivalGuideCategory> {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val result = mutableListOf<SurvivalGuideCategory>()
            orderedAssetFiles.forEachIndexed { idx, fileName ->
                val raw = context.assets.open("survival/$fileName")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONObject(raw)
                val catId = root.getString("id")
                val scenariosArr = root.getJSONArray("scenarios")
                val scenarios = buildList {
                    for (sIdx in 0 until scenariosArr.length()) {
                        val sObj = scenariosArr.getJSONObject(sIdx)
                        val scenId = sObj.getString("id")
                        val itemsArr = sObj.getJSONArray("items")
                        val items = buildList {
                            for (iIdx in 0 until itemsArr.length()) {
                                val itemObj = itemsArr.getJSONObject(iIdx)
                                add(
                                    SurvivalPhrase(
                                        id = "${catId}_${scenId}_$iIdx",
                                        role = itemObj.optString("r", "YOU"),
                                        korean = itemObj.getString("k"),
                                        nepali = itemObj.getString("n"),
                                        english = itemObj.getString("e"),
                                        tip = itemObj.optString("t", "")
                                    )
                                )
                            }
                        }
                        add(
                            SurvivalScenario(
                                id = scenId,
                                title = sObj.getString("title"),
                                nepaliTitle = sObj.optString("nepaliTitle", ""),
                                items = items
                            )
                        )
                    }
                }
                result.add(
                    SurvivalGuideCategory(
                        id = catId,
                        index = idx,
                        badge = root.getString("badge"),
                        title = root.getString("title"),
                        nepaliTitle = root.optString("nepaliTitle", ""),
                        subtitle = root.optString("subtitle", ""),
                        scenarios = scenarios
                    )
                )
            }
            cached = result
            return result
        }
    }

    fun totalEntryCount(context: Context): Int = loadCategories(context).sumOf { it.totalItems }
}
