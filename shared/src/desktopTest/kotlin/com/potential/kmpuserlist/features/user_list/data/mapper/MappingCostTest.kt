package com.potential.kmpuserlist.features.user_list.data.mapper

import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.DurationUnit
import kotlin.time.measureTime

/**
 * A measurement, not a pass/fail check: prints what mapping between layers costs on this
 * machine. Run with: ./gradlew :shared:desktopTest --tests "*MappingCost*" --rerun -i
 */
class MappingCostTest {

    @Test
    fun `cost of mapping 100000 rows to domain entities`() {
        val rows = List(100_000) { UserEntry(it.toLong(), null, "User $it", 30L, false) }
        var mapped = 0

        repeat(5) { mapped = rows.map { it.toDomain() }.size } // warm up the JIT

        val times = List(10) {
            measureTime { mapped = rows.map { it.toDomain() }.size }.toDouble(DurationUnit.MILLISECONDS)
        }.sorted()
        val median = (times[4] + times[5]) / 2

        assertEquals(rows.size, mapped)
        println("Mapping ${rows.size} rows, median of 10 runs: $median ms")
    }
}
