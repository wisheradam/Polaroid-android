package com.instantroom.core

import org.junit.Assert.*
import org.junit.Test

class ManualLoadingTest {
    @Test fun everyStockTraversesSixUnboxingStepsAndRoundTripsAtEveryStage() {
        assertEquals(12, FilmStock.catalog.map { it.assetKey }.toSet().size)
        for (stock in FilmStock.catalog) {
            var load = ManualLoad("test")
            val visited = mutableListOf<ManualStage>()
            while (true) {
                assertEquals(load, ManualLoad.decode(load.encode()))
                if (load.stage.isUnboxing) visited += load.stage
                if (load.stage == ManualStage.CLOSING) break
                load = if (load.stage == ManualStage.SELECT) load.select(stock) else load.advance()
            }
            assertEquals(6, visited.size)
            assertEquals(stock, load.stock)
            assertThrows(IllegalStateException::class.java) { load.advance() }
        }
    }

    @Test fun selectionCannotBeSkippedAndRealignmentRetainsTheSelectedFilm() {
        val initial = ManualLoad("test")
        val stock = FilmStock(FilmFormat.ROUND, Appearance.MONO)
        assertThrows(IllegalStateException::class.java) { initial.select(stock) }
        val selection = generateSequence(initial) { it.advance() }.first { it.stage == ManualStage.SELECT }
        assertThrows(IllegalStateException::class.java) { selection.advance() }
        val carton = selection.select(stock)
        assertEquals(selection, carton.chooseAgain())
        val partial = generateSequence(carton) { it.advance() }.first { it.stage == ManualStage.PARTIAL_INSERTION }
        assertEquals(ManualStage.ALIGNED, partial.realign().stage)
        assertEquals(stock, partial.realign().stock)
        assertNull(ManualLoad.decode("test|CLOSING||"))
    }
}
