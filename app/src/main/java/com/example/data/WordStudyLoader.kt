package com.example.data

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class StudyWordExample(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class StudyWordEntry(
    val id: String = "",
    val korean: String = "",
    val nepaliMeaning: String = "",
    val explanationNepali: String = "",
    val examples: List<StudyWordExample> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class StudyWordListRoot(
    val items: List<StudyWordEntry> = emptyList()
)

data class ConnectorGroup(
    val id: String,
    val sharedNepaliMeaning: String,
    val items: List<StudyWordEntry>
)

private data class ConnectorGroupSpec(
    val id: String,
    val sharedNepaliMeaning: String,
    val entryIds: List<String>
)

object WordStudyLoader {

    @Volatile
    private var cachedAdverbs: List<StudyWordEntry>? = null

    @Volatile
    private var cachedConnectors: List<StudyWordEntry>? = null

    @Volatile
    private var cachedConnectorGroups: List<ConnectorGroup>? = null

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(StudyWordListRoot::class.java) }

    private val connectorGroupSpecs = listOf(
        ConnectorGroupSpec(
            id = "grp_and",
            sharedNepaliMeaning = "अनि / र / यसप्रकार",
            entryIds = listOf("conn_geurigo", "conn_geurihayeo")
        ),
        ConnectorGroupSpec(
            id = "grp_but",
            sharedNepaliMeaning = "तर / अनि नि / यद्यपि",
            entryIds = listOf(
                "conn_geunde",
                "conn_geureonde",
                "conn_hajiman",
                "conn_geureona",
                "conn_geureochiman"
            )
        ),
        ConnectorGroupSpec(
            id = "grp_so",
            sharedNepaliMeaning = "त्यसैले / तसर्थ / त्यसकारण",
            entryIds = listOf(
                "conn_geuraeseo",
                "conn_geureonikka",
                "conn_geureoni",
                "conn_geureomeuro",
                "conn_ttaraseo"
            )
        ),
        ConnectorGroupSpec(
            id = "grp_even_so",
            sharedNepaliMeaning = "तैपनि",
            entryIds = listOf("conn_geuraedo")
        ),
        ConnectorGroupSpec(
            id = "grp_reason",
            sharedNepaliMeaning = "किनभने / त्यसको कारण चाहिँ",
            entryIds = listOf("conn_waenyahamyeon", "conn_geu_iyuneun")
        ),
        ConnectorGroupSpec(
            id = "grp_thanks",
            sharedNepaliMeaning = "त्यसको कृपाले / त्यसैले गर्दा (राम्रो नतिजा)",
            entryIds = listOf("conn_deokbune")
        ),
        ConnectorGroupSpec(
            id = "grp_negative_cause",
            sharedNepaliMeaning = "त्यही कारणले / दोषले (नचाहेको नतिजा)",
            entryIds = listOf("conn_geu_barame", "conn_geu_tase")
        ),
        ConnectorGroupSpec(
            id = "grp_result",
            sharedNepaliMeaning = "त्यसको नतिजा स्वरूप",
            entryIds = listOf("conn_geu_gyeolgwa")
        ),
        ConnectorGroupSpec(
            id = "grp_moreover",
            sharedNepaliMeaning = "त्यसमाथि / झन् त्यसमाथि",
            entryIds = listOf("conn_gedaga", "conn_deoguna", "conn_deougi")
        ),
        ConnectorGroupSpec(
            id = "grp_not_only",
            sharedNepaliMeaning = "त्यति मात्र होइन / त्यो मात्र होइन",
            entryIds = listOf("conn_ppunman_anira", "conn_geuppunman_anira")
        ),
        ConnectorGroupSpec(
            id = "grp_also",
            sharedNepaliMeaning = "साथै / त्यस्तै गरी / समान रूपमा",
            entryIds = listOf("conn_ttohan", "conn_aulleo", "conn_machangajiro", "conn_iwagachi")
        ),
        ConnectorGroupSpec(
            id = "grp_first",
            sharedNepaliMeaning = "पहिले / सबैभन्दा पहिले",
            entryIds = listOf("conn_meonjeo", "conn_useon")
        ),
        ConnectorGroupSpec(
            id = "grp_next",
            sharedNepaliMeaning = "त्यसपछि / अनि त्यसपछि",
            entryIds = listOf(
                "conn_geu_daeume",
                "conn_geureogo_naseo",
                "conn_geurigo_naseo",
                "conn_daeumeuro"
            )
        ),
        ConnectorGroupSpec(
            id = "grp_finally",
            sharedNepaliMeaning = "अन्तिममा / अन्त्यमा",
            entryIds = listOf("conn_majimageuro", "conn_kkeuteuro")
        ),
        ConnectorGroupSpec(
            id = "grp_then",
            sharedNepaliMeaning = "त्यसो भए / त्यसो हो भने",
            entryIds = listOf("conn_geureomyeon", "conn_geureom", "conn_geureotamyeon")
        ),
        ConnectorGroupSpec(
            id = "grp_otherwise",
            sharedNepaliMeaning = "नत्र भने / होइन भने",
            entryIds = listOf("conn_geureochi_aneumyeon", "conn_animyeon")
        ),
        ConnectorGroupSpec(
            id = "grp_if",
            sharedNepaliMeaning = "यदि / मानिलिऊँ",
            entryIds = listOf("conn_manyage", "conn_manil", "conn_seollyeong")
        ),
        ConnectorGroupSpec(
            id = "grp_other_hand",
            sharedNepaliMeaning = "अर्कोतर्फ / अर्कोतिर",
            entryIds = listOf("conn_banmyeone", "conn_hanpyeon")
        ),
        ConnectorGroupSpec(
            id = "grp_opposite",
            sharedNepaliMeaning = "बरु उल्टै / विपरीत रूपमा",
            entryIds = listOf("conn_ohiryeo", "conn_bandaero", "conn_geuwa_bandaero")
        ),
        ConnectorGroupSpec(
            id = "grp_example",
            sharedNepaliMeaning = "उदाहरणका लागि",
            entryIds = listOf("conn_yereul_deulmyeon")
        ),
        ConnectorGroupSpec(
            id = "grp_that_is",
            sharedNepaliMeaning = "अर्थात् / अर्को शब्दमा भन्नुपर्दा",
            entryIds = listOf("conn_jeuk", "conn_dasi_malhamyeon")
        ),
        ConnectorGroupSpec(
            id = "grp_summary",
            sharedNepaliMeaning = "सारांशमा / निष्कर्षमा भन्नुपर्दा",
            entryIds = listOf("conn_yoyakhamyeon", "conn_gyeollonjeogeuro")
        ),
        ConnectorGroupSpec(
            id = "grp_end_result",
            sharedNepaliMeaning = "अन्ततः / आखिरमा",
            entryIds = listOf("conn_gyeolguk")
        ),
        ConnectorGroupSpec(
            id = "grp_anyway",
            sharedNepaliMeaning = "जे भए पनि / जे होस्",
            entryIds = listOf("conn_eojjaetdeun", "conn_amuteun", "conn_geugeon_geureotgo")
        ),
        ConnectorGroupSpec(
            id = "grp_actually",
            sharedNepaliMeaning = "वास्तवमा / खासमा",
            entryIds = listOf("conn_sasil", "conn_siljero")
        ),
        ConnectorGroupSpec(
            id = "grp_of_course",
            sharedNepaliMeaning = "पक्कै पनि / स्पष्ट रूपमा",
            entryIds = listOf("conn_mullon", "conn_bunmyeonghi")
        ),
        ConnectorGroupSpec(
            id = "grp_frankly",
            sharedNepaliMeaning = "साँचो भन्नुपर्दा",
            entryIds = listOf("conn_soljikhi")
        ),
        ConnectorGroupSpec(
            id = "grp_maybe_because",
            sharedNepaliMeaning = "सायद त्यसै कारणले होला",
            entryIds = listOf("conn_geuraeseoinji")
        ),
        ConnectorGroupSpec(
            id = "grp_instead",
            sharedNepaliMeaning = "त्यसको सट्टामा / बदलामा",
            entryIds = listOf("conn_daesine", "conn_geudaesin")
        ),
        ConnectorGroupSpec(
            id = "grp_rather",
            sharedNepaliMeaning = "बरु",
            entryIds = listOf("conn_charari")
        ),
        ConnectorGroupSpec(
            id = "grp_even",
            sharedNepaliMeaning = "यहाँसम्म कि / समेत",
            entryIds = listOf("conn_simjieo")
        ),
        ConnectorGroupSpec(
            id = "grp_even_saying_so",
            sharedNepaliMeaning = "त्यसो भन्दैमा",
            entryIds = listOf("conn_geureotago_haeseo")
        ),
        ConnectorGroupSpec(
            id = "grp_perhaps",
            sharedNepaliMeaning = "सायद / कतै",
            entryIds = listOf("conn_eojjeomyeon")
        )
    )

    fun loadAdverbs(context: Context): List<StudyWordEntry> {
        cachedAdverbs?.let { return it }
        synchronized(this) {
            cachedAdverbs?.let { return it }
            val json = context.assets.open("grammar/adverbs.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedAdverbs = parsed
            return parsed
        }
    }

    fun loadConnectors(context: Context): List<StudyWordEntry> {
        cachedConnectors?.let { return it }
        synchronized(this) {
            cachedConnectors?.let { return it }
            val json = context.assets.open("grammar/connectors.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedConnectors = parsed
            return parsed
        }
    }

    fun loadConnectorGroups(context: Context): List<ConnectorGroup> {
        cachedConnectorGroups?.let { return it }
        synchronized(this) {
            cachedConnectorGroups?.let { return it }
            val grouped = groupConnectors(loadConnectors(context))
            cachedConnectorGroups = grouped
            return grouped
        }
    }

    fun findConnectorGroupIdForEntry(context: Context, entryId: String): String {
        val groups = loadConnectorGroups(context)
        return groups.firstOrNull { grp ->
            grp.id == entryId || grp.items.any { it.id == entryId }
        }?.id ?: groups.firstOrNull()?.id ?: entryId
    }

    internal fun groupConnectors(entries: List<StudyWordEntry>): List<ConnectorGroup> {
        val byId = entries.associateBy { it.id }
        val consumedIds = hashSetOf<String>()
        val groups = mutableListOf<ConnectorGroup>()

        for (spec in connectorGroupSpecs) {
            val matched = spec.entryIds.mapNotNull { id -> byId[id] }
            if (matched.isNotEmpty()) {
                groups.add(
                    ConnectorGroup(
                        id = spec.id,
                        sharedNepaliMeaning = spec.sharedNepaliMeaning,
                        items = matched
                    )
                )
                matched.forEach { consumedIds.add(it.id) }
            }
        }

        for (entry in entries) {
            if (entry.id !in consumedIds) {
                groups.add(
                    ConnectorGroup(
                        id = entry.id,
                        sharedNepaliMeaning = entry.nepaliMeaning,
                        items = listOf(entry)
                    )
                )
            }
        }

        return groups
    }

    internal fun parseJson(rawJson: String): List<StudyWordEntry> {
        val root = adapter.fromJson(rawJson) ?: return emptyList()
        return root.items.filter { it.id.isNotBlank() && it.korean.isNotBlank() }
    }
}
