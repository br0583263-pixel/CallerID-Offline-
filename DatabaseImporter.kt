
package com.callerid.offline

import android.content.Context

object DatabaseImporter {

    fun importIfEmpty(
        context: Context,
        database: CallerDatabase
    ) {

        if (database.count() > 0) return

        context.assets.open("callers.csv")
            .bufferedReader(Charsets.UTF_8)
            .useLines { lines ->

                lines.drop(1).forEach { line ->

                    val columns = line.split(",", limit = 3)

                    if (columns.size == 3) {
                        database.upsert(
                            CallerEntry(
                                columns[0],
                                columns[1],
                                columns[2]
                            )
                        )
                    }
                }
            }
    }
}
