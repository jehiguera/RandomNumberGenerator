package com.jehiguera.randomnumbergenerator

import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomRulesTest {
    @Test
    fun rouletteLandsOnEachSelectedSectorFromSuccessiveSpins() {
        for (size in listOf(2, 3, 5, 6, 12, 24)) {
            var rotation = 0f
            repeat(3) {
                for (winner in 0 until size) {
                    val landing = RandomRules.landingRotation(rotation, winner, size)
                    assertTrue("Spin must travel forward by at least one turn", landing - rotation >= 360f)
                    assertEquals("Visible sector for size $size", winner, RandomRules.sectorAtPointer(landing, size))
                    rotation = landing
                }
            }
        }
    }

    @Test
    fun teamsIncludeEveryParticipantAndSizesDifferByAtMostOne() {
        val people = List(23) { "Participant $it" }
        for (teamCount in listOf(2, 3, 7, 10)) {
            val teams = RandomRules.balancedTeams(people, teamCount, Random(42))
            assertEquals(teamCount, teams.size)
            assertEquals(people.sorted(), teams.flatten().sorted())
            val sizes = teams.map { it.size }
            assertTrue(sizes.max() - sizes.min() <= 1)
        }
    }

    @Test
    fun teamsRejectMoreTeamsThanPeople() {
        assertThrows(IllegalArgumentException::class.java) {
            RandomRules.balancedTeams(listOf("Ana", "Luis"), 3, Random(42))
        }
    }

    @Test
    fun uniqueSamplingIncludesEveryValueForAFullRangeRequest() {
        val result = RandomRules.randomNumbers(-10, 10, 21, true, Random(42))
        assertEquals((-10..10).toList(), result.sorted())
    }

    @Test
    fun supportsTheFullSignedIntegerRangeAndARepeatedSingleton() {
        val result = RandomRules.randomNumbers(Int.MIN_VALUE, Int.MAX_VALUE, 1000, true, Random(42))
        assertEquals(1000, result.size)
        assertEquals(1000, result.toSet().size)
        assertTrue(result.any { it < 0 } && result.any { it >= 0 })
        assertEquals(List(4) { -5 }, RandomRules.randomNumbers(-5, -5, 4, false, Random(42)))
    }

    @Test
    fun rejectsInvalidOrImpossibleRanges() {
        listOf(Triple(4, 3, 1), Triple(1, 2, 3), Triple(1, 2, 0)).forEach { (min, max, count) ->
            assertThrows(IllegalArgumentException::class.java) {
                RandomRules.randomNumbers(min, max, count, true, Random(42))
            }
        }
    }
}
