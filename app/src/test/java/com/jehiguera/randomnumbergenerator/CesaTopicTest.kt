package com.jehiguera.randomnumbergenerator

import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CesaTopicTest {
    @Test
    fun eachCycleUsesAllEightTopicsOnceAndNeverRepeatsAcrossCycles() {
        for (seed in 0L..30L) {
            var remaining = 0
            var previous: CesaTopic? = null
            val rng = Random(seed)
            repeat(8) {
                val cycle = List(CesaTopic.entries.size) {
                    val draw = drawCesaTopic(remaining, previous, rng)
                    assertNotEquals(previous, draw.topic)
                    previous = draw.topic
                    remaining = draw.remaining
                    draw.topic
                }
                assertEquals(8, cycle.distinct().size)
                assertEquals(0, remaining)
            }
        }
    }
}
