package com.wonddak.coinaverage

import com.wonddak.coinaverage.util.duplicateCount
import com.wonddak.coinaverage.util.parseBackup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupPreviewTest {
    @Test fun countsRepeatedAndExistingNamesBeforeImport() {
        val data = parseBackup("""{"data":[{"name":"A","detail":[]},{"name":"B","detail":[]},{"name":"B","detail":[]}]}""")
        assertEquals(2, data.duplicateCount(listOf("A")))
    }

    @Test fun rejectsInvalidFilesBeforeConfirmation() {
        for (input in listOf("", "{}", """{"data":[]}""",
            """{"data":[{"name":"A","detail":[{"price":"abc","count":1}]}]}""",
            """{"data":[{"name":"A","detail":[{"price":1,"count":-1}]}]}"""
        )) assertThrows(IllegalArgumentException::class.java) { parseBackup(input) }
    }
}
