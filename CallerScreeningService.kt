
package com.callerid.offline

import android.telecom.Call
import android.telecom.CallScreeningService

class CallerScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {

        val number =
            callDetails.handle?.schemeSpecificPart.orEmpty()

        val database = CallerDatabase(applicationContext)

        val match = database.find(number)

        if (match != null) {

            CallerNotification.show(
                applicationContext,
                "שיחה נכנסת: ${match.name}",
                "${match.category} · $number"
            )
        }

        respondToCall(
            callDetails,
            CallResponse.Builder().build()
        )

        database.close()
    }
}
