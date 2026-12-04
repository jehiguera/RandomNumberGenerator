package com.jehiguera.randomnumbergenerator

import java.util.Random

internal object RandomRules {
    private fun normalize(degrees: Float): Float = ((degrees % 360f) + 360f) % 360f

    // Sector zero starts at twelve o'clock; sectors increase clockwise.
    fun sectorAtPointer(rotation: Float, optionCount: Int): Int {
        require(optionCount > 0)
        return (normalize(-rotation) / (360f / optionCount)).toInt().coerceAtMost(optionCount - 1)
    }

    fun landingRotation(current: Float, winner: Int, optionCount: Int): Float {
        require(optionCount > 0 && winner in 0 until optionCount)
        val center = (winner + 0.5f) * 360f / optionCount
        return current + 1080f + normalize(-center - current)
    }

    fun balancedTeams(names: List<String>, teamCount: Int, rng: Random): List<List<String>> {
        require(teamCount in 2..names.size)
        val shuffled = names.toMutableList()
        java.util.Collections.shuffle(shuffled, rng)
        val groups = List(teamCount) { mutableListOf<String>() }
        shuffled.forEachIndexed { index, name -> groups[index % teamCount].add(name) }
        return groups
    }

    fun randomNumbers(min: Int, max: Int, count: Int, unique: Boolean, rng: Random): List<Int> {
        require(min <= max && count in 1..10_000)
        val range = max.toLong() - min + 1
        require(!unique || count.toLong() <= range)
        if (!unique) return List(count) { (min.toLong() + rng.nextLongBounded(range)).toInt() }

        // Sparse Fisher-Yates: no repeated draws near a full range and no allocation
        // proportional to the range, which can span all four billion Int values.
        val swapped = HashMap<Long, Long>()
        return List(count) { index ->
            val end = range - 1L - index
            val draw = rng.nextLongBounded(end + 1)
            val chosen = swapped.remove(draw) ?: draw
            if (draw != end) swapped[draw] = swapped.remove(end) ?: end
            (min.toLong() + chosen).toInt()
        }
    }

    private fun Random.nextLongBounded(bound: Long): Long {
        require(bound > 0)
        var bits: Long
        var value: Long
        do {
            bits = nextLong().ushr(1)
            value = bits % bound
        } while (bits - value + (bound - 1) < 0L)
        return value
    }
}
