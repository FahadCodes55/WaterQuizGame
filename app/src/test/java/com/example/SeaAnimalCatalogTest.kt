package com.example

import com.example.ui.components.SeaAnimalBehavior
import com.example.ui.components.SeaAnimalCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SeaAnimalCatalogTest {

    @Test
    fun catalogHasAllTenDistinctSpeciesAndCorrectBehaviors() {
        val all = SeaAnimalCatalog.allSpecies
        assertEquals(10, all.size)
        assertEquals(10, all.map { it.id }.toSet().size)
        assertEquals(10, all.map { it.drawableRes }.toSet().size)

        val byId = all.associateBy { it.id }
        assertEquals(SeaAnimalBehavior.FLOAT_DRIFT, byId.getValue("jellyfish").behavior)
        assertEquals(SeaAnimalBehavior.FLOAT_DRIFT, byId.getValue("octopus").behavior)
        assertEquals(SeaAnimalBehavior.GLIDE_MID, byId.getValue("baby_dolphin").behavior)
        assertEquals(SeaAnimalBehavior.BOTTOM_CRAWL, byId.getValue("crab").behavior)
        assertEquals(SeaAnimalBehavior.BOTTOM_CRAWL, byId.getValue("starfish").behavior)
        assertEquals(SeaAnimalBehavior.BOTTOM_CRAWL, byId.getValue("sea_snail").behavior)
        assertEquals(SeaAnimalBehavior.SWIM_ACROSS, byId.getValue("seahorse").behavior)
        assertEquals(SeaAnimalBehavior.SWIM_ACROSS, byId.getValue("angelfish").behavior)
        assertEquals(SeaAnimalBehavior.SWIM_ACROSS, byId.getValue("turtle").behavior)
        assertEquals(SeaAnimalBehavior.SWIM_ACROSS, byId.getValue("pink_fish").behavior)
    }

    @Test
    fun initialSelectionReturnsAtMostThreeDistinctAnimals() {
        assertEquals(3, SeaAnimalCatalog.MAX_ACTIVE_ANIMALS)
        for (zone in 1..5) {
            val picked = SeaAnimalCatalog.pickInitialSpecies(
                zoneNumber = zone,
                count = 10, // even if caller asks for more, capped at MAX_ACTIVE_ANIMALS (3)
                random = Random(zone * 37)
            )
            assertEquals(SeaAnimalCatalog.MAX_ACTIVE_ANIMALS, picked.size)
            assertEquals(3, picked.map { it.id }.toSet().size)
        }
    }

    @Test
    fun replacementExcludesActiveAnimalsAndPrefersZoneAnimals() {
        val rng = Random(42)
        val activeIds = setOf("seahorse", "angelfish", "turtle", "pink_fish")
        repeat(40) {
            val replacement = SeaAnimalCatalog.pickReplacementSpecies(
                zoneNumber = 5,
                excludeIds = activeIds,
                random = rng
            )
            assertFalse(replacement.id in activeIds)
        }

        // Verify zone preference meaningfully biases toward zone 5's preferred species
        var zone5PreferredHits = 0
        val trials = 300
        repeat(trials) {
            val picked = SeaAnimalCatalog.pickReplacementSpecies(
                zoneNumber = 5,
                excludeIds = emptySet(),
                random = rng
            )
            if (5 in picked.preferredZones) zone5PreferredHits++
        }
        assertTrue(
            "Expected zone 5 preferred animals to appear > 60% of the time, got $zone5PreferredHits/$trials",
            zone5PreferredHits > trials * 0.60
        )
    }
}
