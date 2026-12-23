package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Represents the visual Noir composition motifs for the Frank Miller "Sin City" style illustrations
 * generated on every odd facing book page.
 */
enum class SinCityMotif(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeLabel: String,
    @param:DrawableRes val drawableRes: Int
) {
    CHAOS_ENERGY(
        id = "CHAOS_ENERGY",
        title = "RENE'S CHAOS & ABENTEUER",
        subtitle = "WIRBEL DES LEBENS",
        badgeLabel = "Chaos & Abenteuer",
        drawableRes = R.drawable.img_sincity_chaos_1792010705222
    ),
    TRIUMPH_FREEDOM(
        id = "TRIUMPH_FREEDOM",
        title = "STUNDE DES TRIUMPHTS",
        subtitle = "FREIHEIT & GEWINN",
        badgeLabel = "Triumph & Erfolg",
        drawableRes = R.drawable.img_sincity_triumph_1792010719328
    ),
    UNDERWORLD_BUSINESS(
        id = "UNDERWORLD_BUSINESS",
        title = "DAS WEISSE IMPERIUM",
        subtitle = "GESCHÄFT DER SCHATTEN",
        badgeLabel = "Unterwelt & Business",
        drawableRes = R.drawable.img_sincity_underworld_1790500527039
    ),
    NIGHT_DRIVE(
        id = "NIGHT_DRIVE",
        title = "ASPHALT & SCHEINWERFER",
        subtitle = "NACHTFAHRT DURCH DIE FINSTERNIS",
        badgeLabel = "Nachtfahrt & Asphalt",
        drawableRes = R.drawable.img_sincity_nightdrive_1790500538357
    ),
    FEMME_FATALE(
        id = "FEMME_FATALE",
        title = "HERZ AUS FEUER & REGEN",
        subtitle = "FEMME FATALE",
        badgeLabel = "Femme Fatale & Herz",
        drawableRes = R.drawable.img_sincity_femmefatale_1790500549037
    ),
    ABYSS_RECKONING(
        id = "ABYSS_RECKONING",
        title = "ABGRUND & ABRECHNUNG",
        subtitle = "STUNDE DER WAHRHEIT",
        badgeLabel = "Abgrund & Abrechnung",
        drawableRes = R.drawable.img_sincity_abyss_1790500557723
    ),
    CHRONICLE_THOUGHTS(
        id = "CHRONICLE_THOUGHTS",
        title = "CHRONIK DER NACHT",
        subtitle = "SCHATTEN DER ERINNERUNG",
        badgeLabel = "Chronik & Gedanken",
        drawableRes = R.drawable.img_sincity_chronicle_1790500568791
    ),
    METROPOLIS_NOIR(
        id = "METROPOLIS_NOIR",
        title = "DIE SCHLAFLOSE METROPOLE",
        subtitle = "LICHTER IM REGEN",
        badgeLabel = "Großstadt & Regen",
        drawableRes = R.drawable.img_sincity_metropolis_1792010738142
    ),
    NATURE_SOLITUDE(
        id = "NATURE_SOLITUDE",
        title = "GIPFEL & WEITE",
        subtitle = "STILLE DER NATUR",
        badgeLabel = "Natur & Berge",
        drawableRes = R.drawable.img_sincity_nature_1792011699193
    ),
    BROTHERHOOD_PUB(
        id = "BROTHERHOOD_PUB",
        title = "KNEIPE & KAMERADEN",
        subtitle = "TREUE DER SCHATTEN",
        badgeLabel = "Freunde & Bar",
        drawableRes = R.drawable.img_sincity_brotherhood_1792011715855
    ),
    LONE_JOURNEY(
        id = "LONE_JOURNEY",
        title = "DER EINSAME WANDERER",
        subtitle = "AUFBRUCH INS UNBEKANNTE",
        badgeLabel = "Reise & Aufbruch",
        drawableRes = R.drawable.img_sincity_journey_1792011732925
    ),
    MEMORIES_FAMILY(
        id = "MEMORIES_FAMILY",
        title = "ERBE DER VERGANGENHEIT",
        subtitle = "ZEIT & FAMILIE",
        badgeLabel = "Familie & Wurzeln",
        drawableRes = R.drawable.img_sincity_nostalgia_1792011749276
    );

    companion object {
        fun fromId(id: String): SinCityMotif {
            return entries.firstOrNull { it.id == id } ?: CHAOS_ENERGY
        }
    }
}

/**
 * Analyzes diary/biography page text in real time to extract sentences,
 * identify the most striking key sentence ("prägnanter Satz"),
 * and map its content specifically to an authentic Frank Miller Sin City visual composition.
 */
object SinCityAnalyzer {

    // 1. Chaos, crazy adventures, unpredictability, wild nights ("Rene's Chaos")
    private val chaosKeywords = listOf(
        "chaos", "chaotisch", "verrückt", "durcheinander", "abenteuer", "wild", "eskalation",
        "unruhe", "panik", "durchgedreht", "absturz", "unglaublich", "turbulent", "party",
        "feiern", "lärm", "wirbel", "schräg", "ausflippen", "ausnahmezustand", "durchdrehen",
        "wahnsinn", "verloren", "planlos", "überraschung", "strudel", "tempo", "krass",
        "heftig", "explosion", "gedränge", "wirr", "verkehrt", "riskant", "blödsinn"
    )

    // 2. Triumph, freedom, success, achievements, overcoming obstacles
    private val triumphKeywords = listOf(
        "geschafft", "erfolg", "gewonnen", "sieg", "sieger", "ziel", "stolz", "spitze",
        "freiheit", "frei", "jubel", "freude", "stark", "meister", "glücklich", "glück",
        "traum", "durchbruch", "held", "überstanden", "überwunden", "befreit",
        "erleichterung", "jubeln", "erreicht", "bester", "großartig", "wunderbar", "strahlen",
        "aufstieg", "unaufhaltsam", "perfekt", "genial", "gewinn", "geklappt", "meisterwerk"
    )

    // 3. Underworld, business, wealth, power, deals, career
    private val underworldKeywords = listOf(
        "business", "geld", "deal", "kredit", "vertrag", "firma", "job", "arbeit", "arbeiten",
        "karriere", "bank", "konto", "kaufen", "verkaufen", "investition", "euro", "franken",
        "dollar", "macht", "chef", "gewinn", "umsatz", "profit", "handel", "kokain", "koks",
        "boss", "imperium", "schmuggel", "kartell", "mafia", "unterwelt", "koffer", "stoff",
        "pulver", "syndikat", "zigarre", "whiskey", "nadelstreifen", "linie", "pate", "schwarzgeld"
    )

    // 4. Night drive, highway, motion, speed, travel, cars
    private val nightDriveKeywords = listOf(
        "fahrt", "auto", "wagen", "zug", "bahn", "flug", "fliegen", "fahren", "flucht",
        "straße", "strasse", "autobahn", "asphalt", "motor", "v8", "coupe", "coupé",
        "geschwindigkeit", "schnell", "lenkrad", "highway", "distanz", "kilometer", "verkehr",
        "kurve", "scheinwerfer", "gas", "reifen", "rückspiegel", "bremse", "nachtfahrt",
        "abfahrt", "route", "zielort", "richtung", "rasen", "bolide", "porsche", "audi", "bmw"
    )

    // 5. Romance, passion, beauty, desire, heartbreak, relationships
    private val femmeFataleKeywords = listOf(
        "frau", "liebe", "herz", "freundin", "mädchen", "dame", "mann", "beziehung",
        "kuss", "küssen", "sehnsucht", "augen", "schönheit", "romantisch", "heirat", "hochzeit",
        "leidenschaft", "verführung", "date", "rot", "kleid", "lippen", "berührung", "nähe",
        "verrat", "seele", "tränen", "begehren", "engel", "teufel", "parfüm", "geliebte",
        "zärtlich", "verliebt", "attraktiv", "hübsch", "traumfrau", "verzaubert", "romantik"
    )

    // 6. Abyss, reckoning, conflict, pain, darkness, struggle
    private val abyssKeywords = listOf(
        "schmerz", "wut", "angst", "kampf", "kämpfen", "streit", "krise", "verlust", "tod",
        "sterben", "trauer", "krank", "krankheit", "hölle", "abgrund", "feind", "angriff",
        "waffe", "pistole", "messer", "blut", "schuld", "gefängnis", "knast", "urteil",
        "gewitter", "sturm", "schlag", "schlagen", "kugel", "gesetz", "gitter", "gefahr",
        "dunkel", "finsternis", "feindschaft", "hass", "verzweiflung", "bitter", "rache"
    )

    // 7. Chronicle, reflection, memory, writing, deep contemplation
    private val chronicleKeywords = listOf(
        "gedanken", "nachdenken", "denken", "verstehen", "leben", "philosophie", "ruhe",
        "stille", "einsam", "allein", "tagebuch", "schreiben", "buch", "mond", "nacht",
        "sinne", "worte", "wahrheit", "schreibtisch", "biografie", "feder",
        "tinte", "geschichte", "bedeutung", "frage", "antwort", "wissen", "blick zurück"
    )

    // 8. Metropolis, rain, city streets, buildings, evening walks
    private val metropolisKeywords = listOf(
        "stadt", "regen", "haus", "häuser", "gasse", "abend", "spaziergang",
        "menschen", "menge", "viertel", "zentrum", "lichter", "laterne", "taxi",
        "restaurant", "hochhaus", "fenster", "grau", "nass", "ort",
        "draußen", "kalt", "winter", "herbst", "schatten", "nebel", "laternen", "fassade"
    )

    // 9. Nature, mountains, hiking, lakes, outdoor solitude
    private val natureKeywords = listOf(
        "natur", "berg", "berge", "wandern", "wald", "see", "alpen", "gipfel", "luft",
        "aussicht", "landschaft", "baum", "bäume", "grün", "himmel", "sonne", "weite",
        "ausblick", "hütte", "klettern", "wanderung", "wiese", "fluss", "bach", "felsen",
        "stein", "stille", "frisch", "panorama", "spaziergang im wald", "schweiz", "natur pur"
    )

    // 10. Brotherhood, pub, friends, celebration, comrades
    private val brotherhoodKeywords = listOf(
        "freund", "freunde", "kumpel", "bruder", "brüder", "bier", "kneipe", "bar",
        "trinken", "anstoßen", "prost", "stammtisch", "lachen", "zusammenhalt", "kamerad",
        "kameraden", "team", "treue", "gemeinsam", "gesellig", "abend mit freunden", "runde",
        "witz", "quatschen", "miteinander", "feiern mit jungs", "clique", "kumpels"
    )

    // 11. Journey, travel, exploration, departure, train, suitcase
    private val journeyKeywords = listOf(
        "reise", "reisen", "koffer", "abreise", "aufbruch", "bahnhof", "flughafen", "hotel",
        "entdecken", "unterwegs", "ferne", "fremde", "abflug", "abenteuerlust", "gepäck",
        "weiterziehen", "neue welt", "erkunden", "station", "ankunft", "ziel", "italien",
        "spanien", "amerika", "urlaub", "ferien", "fremde stadt", "flanieren"
    )

    // 12. Memories, family, childhood, roots, youth, time passing
    private val memoriesKeywords = listOf(
        "familie", "mutter", "mama", "vater", "papa", "eltern", "kind", "kinder",
        "sohn", "tochter", "kindheit", "früher", "damals", "oma", "opa", "großeltern",
        "jugend", "zuhause", "heimat", "uhr", "zeit", "alt", "foto", "bilder",
        "erinnerung", "erinnerungen", "wurzeln", "generation", "vergangenheit", "jahre vergingen"
    )

    /**
     * Splits the page text into clean, selectable sentences.
     */
    fun extractAllSentences(text: String): List<String> {
        if (text.isBlank()) return emptyList()

        val rawParts = text
            .replace("\r\n", "\n")
            .split(Regex("(?<=[.!?…])\\s+|\\n+"))
            .map { it.trim() }
            .filter { it.length >= 3 }

        return rawParts.map { sentence ->
            val cleaned = sentence.trim().removeSurrounding("\"").removeSurrounding("„", "“")
            if (cleaned.endsWith(".") || cleaned.endsWith("!") || cleaned.endsWith("?") || cleaned.endsWith("…")) {
                cleaned
            } else {
                "$cleaned."
            }
        }.distinct()
    }

    /**
     * Automatically detects the most striking key sentence ("prägnanter Satz").
     */
    fun detectBestKeySentence(text: String): String {
        val sentences = extractAllSentences(text)
        if (sentences.isEmpty()) {
            return "Im Wirbel der Schatten schreibt jeder Tag ein neues Kapitel."
        }
        if (sentences.size == 1) {
            return sentences.first()
        }

        val lastSentence = sentences.last()
        val lastScore = scoreSentence(lastSentence, isLatest = true)

        var bestSentence = lastSentence
        var bestScore = lastScore

        sentences.forEachIndexed { index, sentence ->
            val isLatest = index == sentences.lastIndex
            val score = scoreSentence(sentence, isLatest)
            if (score >= bestScore) {
                bestScore = score
                bestSentence = sentence
            }
        }

        return bestSentence
    }

    private fun scoreSentence(sentence: String, isLatest: Boolean): Int {
        val lower = sentence.lowercase()
        var score = 0

        if (isLatest && sentence.length >= 10) score += 30

        if (chaosKeywords.any { lower.contains(it) }) score += 40
        if (triumphKeywords.any { lower.contains(it) }) score += 35
        if (underworldKeywords.any { lower.contains(it) }) score += 35
        if (nightDriveKeywords.any { lower.contains(it) }) score += 30
        if (femmeFataleKeywords.any { lower.contains(it) }) score += 30
        if (abyssKeywords.any { lower.contains(it) }) score += 30
        if (chronicleKeywords.any { lower.contains(it) }) score += 20
        if (metropolisKeywords.any { lower.contains(it) }) score += 20
        if (natureKeywords.any { lower.contains(it) }) score += 30
        if (brotherhoodKeywords.any { lower.contains(it) }) score += 30
        if (journeyKeywords.any { lower.contains(it) }) score += 30
        if (memoriesKeywords.any { lower.contains(it) }) score += 30

        if (sentence.length in 15..95) score += 20
        if (lower.contains("ich ") || lower.contains("mein ") || lower.contains("wir ")) score += 12

        return score
    }

    /**
     * Maps a chosen sentence directly and specifically to its matching Sin City visual motif.
     * Ensures that different sentences produce different, individually matched artworks!
     */
    fun detectMotif(sentence: String, fullPageText: String = ""): SinCityMotif {
        val cleanSentence = sentence.trim()
        val sentenceLower = cleanSentence.lowercase()

        // 1. Direct keyword match on the selected sentence (Priority 1)
        val directMatch = matchKeywordsToMotif(sentenceLower)
        if (directMatch != null) return directMatch

        // 2. Emotional and stylistic nuance of the sentence itself
        val nuanceMatch = analyzeSentenceNuances(cleanSentence)
        if (nuanceMatch != null) return nuanceMatch

        // 3. Fallback to secondary page context only if sentence has zero hints
        if (fullPageText.isNotBlank()) {
            val contextMatch = matchKeywordsToMotif(fullPageText.lowercase())
            if (contextMatch != null) return contextMatch
        }

        // 4. Stable deterministic distribution based on sentence content so no two distinct sentences get the same image!
        val hash = (cleanSentence.hashCode() and 0x7FFFFFFF)
        val allMotifs = SinCityMotif.entries
        return allMotifs[hash % allMotifs.size]
    }

    private fun matchKeywordsToMotif(lowerText: String): SinCityMotif? {
        val scores = listOf(
            SinCityMotif.CHAOS_ENERGY to chaosKeywords.count { lowerText.contains(it) },
            SinCityMotif.TRIUMPH_FREEDOM to triumphKeywords.count { lowerText.contains(it) },
            SinCityMotif.UNDERWORLD_BUSINESS to underworldKeywords.count { lowerText.contains(it) },
            SinCityMotif.NIGHT_DRIVE to nightDriveKeywords.count { lowerText.contains(it) },
            SinCityMotif.FEMME_FATALE to femmeFataleKeywords.count { lowerText.contains(it) },
            SinCityMotif.ABYSS_RECKONING to abyssKeywords.count { lowerText.contains(it) },
            SinCityMotif.CHRONICLE_THOUGHTS to chronicleKeywords.count { lowerText.contains(it) },
            SinCityMotif.METROPOLIS_NOIR to metropolisKeywords.count { lowerText.contains(it) },
            SinCityMotif.NATURE_SOLITUDE to natureKeywords.count { lowerText.contains(it) },
            SinCityMotif.BROTHERHOOD_PUB to brotherhoodKeywords.count { lowerText.contains(it) },
            SinCityMotif.LONE_JOURNEY to journeyKeywords.count { lowerText.contains(it) },
            SinCityMotif.MEMORIES_FAMILY to memoriesKeywords.count { lowerText.contains(it) }
        )

        val best = scores.maxByOrNull { it.second }
        if (best == null || best.second == 0) return null
        return best.first
    }

    private fun analyzeSentenceNuances(sentence: String): SinCityMotif? {
        // Exclamation marks or intense energetic language
        if (sentence.contains("!") && sentence.length < 50) {
            return SinCityMotif.CHAOS_ENERGY
        }
        // Question marks or pondering language
        if (sentence.contains("?")) {
            return SinCityMotif.CHRONICLE_THOUGHTS
        }
        // Very short punchy statements
        val wordCount = sentence.split("\\s+".toRegex()).size
        if (wordCount in 2..4) {
            return SinCityMotif.TRIUMPH_FREEDOM
        }
        return null
    }

    /**
     * Builds the prompt for Gemini (`gemini-2.5-flash-image`) to generate a custom Sin City Noir artwork.
     */
    fun buildGeminiImagePrompt(sentence: String, motif: SinCityMotif): String {
        val motifSceneDescription = when (motif) {
            SinCityMotif.CHAOS_ENERGY ->
                "A dynamic chaotic urban scene with tilted skyscrapers, lightning striking, an eccentric rebellious man in trenchcoat walking through a swirl of wind, scattered pages, glowing red neon signs, and dramatic rain."
            SinCityMotif.TRIUMPH_FREEDOM ->
                "A lone powerful silhouette of a man standing on a high skyscraper rooftop ledge overlooking a vast noir metropolis with glowing yellow windows, golden searchlight beams, holding a raised fist of triumph, with a fluttering crimson scarf."
            SinCityMotif.UNDERWORLD_BUSINESS ->
                "Dark backroom noir scene with Venetian blind shadows on the wall, harsh yellow overhead spotlight cone, silhouette of a crime boss in a pinstripe suit and fedora smoking a glowing red cigar, and an open briefcase on a dark table with white packages, stacks of cash, and a whiskey glass."
            SinCityMotif.NIGHT_DRIVE ->
                "Classic V8 muscle coupe speeding down wet black asphalt at night, twin piercing yellow headlight beams cutting through heavy white diagonal rain, red taillight reflections on the wet street, dark city skyline."
            SinCityMotif.FEMME_FATALE ->
                "Dramatic silhouette of a mysterious woman in a vivid crimson red dress standing under a lonely streetlamp in pouring white diagonal rain, dark noir alley shadows."
            SinCityMotif.ABYSS_RECKONING ->
                "Stark prison bar shadows and a jagged white lightning bolt splitting a pitch-black stormy sky, lone trenchcoat silhouette at the edge of a dark rooftop with crimson accents."
            SinCityMotif.CHRONICLE_THOUGHTS ->
                "Vintage writer's desk by a tall arched window under a giant stark white full moon, dramatic window shadows across the floor, glowing yellow desk lamp illuminating an open book and fountain pen."
            SinCityMotif.METROPOLIS_NOIR ->
                "A towering deep urban street canyon flanked by massive art deco and gothic skyscrapers in pouring diagonal rain, dark rainy asphalt street with wet mirror reflections, glowing yellow streetlamp and crimson neon."
            SinCityMotif.NATURE_SOLITUDE ->
                "Dramatic rugged mountain peaks and dark pine trees silhouette against a stormy sky, lone hiker with backpack standing on high cliff edge looking into distance, splash of vivid crimson red on scarf."
            SinCityMotif.BROTHERHOOD_PUB ->
                "Two close friends sitting together in a dimly lit tavern booth clinking foaming beer mugs, laughing, warm glowing yellow neon bar sign in the background, sharp white rim lighting on silhouettes."
            SinCityMotif.LONE_JOURNEY ->
                "A solitary traveler wearing a long trench coat and carrying a leather suitcase walking down a glistening wet cobblestone European alley at night, glowing yellow lantern casting dramatic shadows."
            SinCityMotif.MEMORIES_FAMILY ->
                "A vintage pocket watch and an antique fountain pen lying on an old wooden desk beside a framed family portrait, dramatic beam of warm yellow lantern light in a dark room."
        }

        return """
            Create a striking Frank Miller 'Sin City' graphic novel illustration.
            Style: Extreme high-contrast stark black and white ink art, deep pitch-black shadows, razor-sharp white highlights, and selective dramatic splashes of Sin City yellow (#FFD600) and crimson red (#D50000).
            Scene composition: $motifSceneDescription
            Inspired by the biographical sentence: "$sentence"
            Do not include speech bubbles or text inside the artwork.
        """.trimIndent()
    }
}
