package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.model.ZoneCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class SeaAnimalBehavior {
    SWIM_ACROSS,
    GLIDE_MID,
    FLOAT_DRIFT,
    BOTTOM_CRAWL
}

data class SeaAnimalSpecies(
    val id: String,
    @DrawableRes val drawableRes: Int,
    val displayName: String,
    val behavior: SeaAnimalBehavior,
    val widthDp: Float,
    val heightDp: Float,
    val baseDurationMs: Int,
    val wobbleSpeed: Float,
    val wobbleAmpDp: Float,
    val preferredZones: Set<Int>
)

object SeaAnimalCatalog {
    const val MAX_ACTIVE_ANIMALS = 3

    val allSpecies: List<SeaAnimalSpecies> = listOf(
        // Existing 4 fish (canvas includes transparent outer margin, hence larger box dimensions)
        SeaAnimalSpecies(
            id = "seahorse",
            drawableRes = R.drawable.fish1,
            displayName = "Seahorse",
            behavior = SeaAnimalBehavior.SWIM_ACROSS,
            widthDp = 82f,
            heightDp = 108f,
            baseDurationMs = 24000,
            wobbleSpeed = 2.2f,
            wobbleAmpDp = 7f,
            preferredZones = setOf(1, 2, 3)
        ),
        SeaAnimalSpecies(
            id = "angelfish",
            drawableRes = R.drawable.fish2,
            displayName = "Angelfish",
            behavior = SeaAnimalBehavior.SWIM_ACROSS,
            widthDp = 142f,
            heightDp = 86f,
            baseDurationMs = 19000,
            wobbleSpeed = 2.0f,
            wobbleAmpDp = 7f,
            preferredZones = setOf(1, 2, 4)
        ),
        SeaAnimalSpecies(
            id = "turtle",
            drawableRes = R.drawable.fish3,
            displayName = "Sea Turtle",
            behavior = SeaAnimalBehavior.SWIM_ACROSS,
            widthDp = 112f,
            heightDp = 138f,
            baseDurationMs = 27000,
            wobbleSpeed = 1.5f,
            wobbleAmpDp = 5f,
            preferredZones = setOf(3, 4, 5)
        ),
        SeaAnimalSpecies(
            id = "pink_fish",
            drawableRes = R.drawable.fish4,
            displayName = "Pink Fish",
            behavior = SeaAnimalBehavior.SWIM_ACROSS,
            widthDp = 134f,
            heightDp = 82f,
            baseDurationMs = 20000,
            wobbleSpeed = 2.6f,
            wobbleAmpDp = 6f,
            preferredZones = setOf(1, 2, 5)
        ),
        // 6 newly added sea animals (tightly trimmed PNG bounds)
        SeaAnimalSpecies(
            id = "jellyfish",
            drawableRes = R.drawable.animal_jellyfish,
            displayName = "Jellyfish",
            behavior = SeaAnimalBehavior.FLOAT_DRIFT,
            widthDp = 60f,
            heightDp = 72f,
            baseDurationMs = 13000,
            wobbleSpeed = 1.6f,
            wobbleAmpDp = 16f,
            preferredZones = setOf(3, 4, 5)
        ),
        SeaAnimalSpecies(
            id = "crab",
            drawableRes = R.drawable.animal_crab,
            displayName = "Crab",
            behavior = SeaAnimalBehavior.BOTTOM_CRAWL,
            widthDp = 62f,
            heightDp = 46f,
            baseDurationMs = 26000,
            wobbleSpeed = 3.0f,
            wobbleAmpDp = 2.5f,
            preferredZones = setOf(1, 2, 4)
        ),
        SeaAnimalSpecies(
            id = "starfish",
            drawableRes = R.drawable.animal_starfish,
            displayName = "Starfish",
            behavior = SeaAnimalBehavior.BOTTOM_CRAWL,
            widthDp = 54f,
            heightDp = 51f,
            baseDurationMs = 30000,
            wobbleSpeed = 1.4f,
            wobbleAmpDp = 2f,
            preferredZones = setOf(1, 2, 5)
        ),
        SeaAnimalSpecies(
            id = "octopus",
            drawableRes = R.drawable.animal_octopus,
            displayName = "Octopus",
            behavior = SeaAnimalBehavior.FLOAT_DRIFT,
            widthDp = 66f,
            heightDp = 63f,
            baseDurationMs = 15000,
            wobbleSpeed = 1.4f,
            wobbleAmpDp = 14f,
            preferredZones = setOf(3, 4, 5)
        ),
        SeaAnimalSpecies(
            id = "baby_dolphin",
            drawableRes = R.drawable.animal_dolphin,
            displayName = "Baby Dolphin",
            behavior = SeaAnimalBehavior.GLIDE_MID,
            widthDp = 96f,
            heightDp = 60f,
            baseDurationMs = 18000,
            wobbleSpeed = 1.8f,
            wobbleAmpDp = 8f,
            preferredZones = setOf(1, 3, 5)
        ),
        SeaAnimalSpecies(
            id = "sea_snail",
            drawableRes = R.drawable.animal_snail,
            displayName = "Sea Snail",
            behavior = SeaAnimalBehavior.BOTTOM_CRAWL,
            widthDp = 58f,
            heightDp = 44f,
            baseDurationMs = 32000,
            wobbleSpeed = 1.2f,
            wobbleAmpDp = 1.5f,
            preferredZones = setOf(2, 3, 5)
        )
    )

    fun zoneNumberForBackground(@DrawableRes backgroundResId: Int): Int {
        return ZoneCatalog.zones.firstOrNull { it.drawableRes == backgroundResId }?.number ?: 1
    }

    fun pickInitialSpecies(
        zoneNumber: Int,
        count: Int = MAX_ACTIVE_ANIMALS,
        random: Random = Random.Default
    ): List<SeaAnimalSpecies> {
        val targetCount = count.coerceIn(1, MAX_ACTIVE_ANIMALS)
        val picked = mutableListOf<SeaAnimalSpecies>()
        val usedIds = mutableSetOf<String>()

        // Encourage a balanced ocean composition at start while honoring zone preferences & randomness
        val desiredBehaviors = listOf(
            SeaAnimalBehavior.SWIM_ACROSS,
            SeaAnimalBehavior.GLIDE_MID,
            SeaAnimalBehavior.FLOAT_DRIFT,
            SeaAnimalBehavior.BOTTOM_CRAWL,
            SeaAnimalBehavior.SWIM_ACROSS
        ).shuffled(random)

        for (i in 0 until targetCount) {
            val chosen = pickReplacementSpecies(
                zoneNumber = zoneNumber,
                excludeIds = usedIds,
                preferredBehavior = desiredBehaviors.getOrNull(i),
                random = random
            )
            picked.add(chosen)
            usedIds.add(chosen.id)
        }
        return picked
    }

    fun pickReplacementSpecies(
        zoneNumber: Int,
        excludeIds: Set<String>,
        preferredBehavior: SeaAnimalBehavior? = null,
        random: Random = Random.Default
    ): SeaAnimalSpecies {
        val available = allSpecies.filter { it.id !in excludeIds }.ifEmpty { allSpecies }

        val weightedPool = available.map { species ->
            var weight = 1
            if (zoneNumber in species.preferredZones) {
                weight += 3
            }
            if (preferredBehavior != null && species.behavior == preferredBehavior) {
                weight += 2
            }
            species to weight
        }

        val totalWeight = weightedPool.sumOf { it.second }.coerceAtLeast(1)
        var roll = random.nextInt(totalWeight)
        for ((species, weight) in weightedPool) {
            roll -= weight
            if (roll < 0) return species
        }
        return available.last()
    }
}

/**
 * Caches ONLY the currently active sea animal bitmaps (max 3) in memory and releases
 * any inactive animal bitmaps immediately when slots rotate.
 */
object SeaAnimalBitmapCache {
    private val activeBitmaps = LinkedHashMap<Int, ImageBitmap>(SeaAnimalCatalog.MAX_ACTIVE_ANIMALS + 1)

    @Synchronized
    fun retainOnly(activeResIds: Set<Int>) {
        val iterator = activeBitmaps.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key !in activeResIds) {
                iterator.remove()
            }
        }
    }

    @Synchronized
    fun getSnapshot(activeResIds: Set<Int>): Map<Int, ImageBitmap> {
        return activeBitmaps.filterKeys { it in activeResIds }
    }

    fun getOrLoad(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        synchronized(this) {
            activeBitmaps[resId]?.let { return it }
        }
        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, options) ?: return null
        val imageBitmap = decoded.asImageBitmap()
        synchronized(this) {
            activeBitmaps[resId] = imageBitmap
        }
        return imageBitmap
    }
}

@Composable
fun rememberActiveSeaAnimalBitmaps(activeResIds: List<Int>): Map<Int, ImageBitmap> {
    val context = LocalContext.current
    val activeKey = remember(activeResIds) { activeResIds.distinct().take(SeaAnimalCatalog.MAX_ACTIVE_ANIMALS) }
    var bitmapMap by remember {
        val activeSet = activeKey.toSet()
        SeaAnimalBitmapCache.retainOnly(activeSet)
        mutableStateOf(SeaAnimalBitmapCache.getSnapshot(activeSet))
    }

    LaunchedEffect(activeKey) {
        val activeSet = activeKey.toSet()
        SeaAnimalBitmapCache.retainOnly(activeSet)
        val loadedMap = withContext(Dispatchers.IO) {
            buildMap {
                for (resId in activeKey) {
                    SeaAnimalBitmapCache.getOrLoad(context, resId)?.let { put(resId, it) }
                }
            }
        }
        SeaAnimalBitmapCache.retainOnly(activeSet)
        bitmapMap = loadedMap
    }

    return bitmapMap
}
