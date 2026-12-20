
package com.callerid.offline

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    private lateinit var database: CallerDatabase
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = CallerDatabase(this)
        DatabaseImporter.importIfEmpty(this, database)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 32)
            layoutDirection = LinearLayout.RTL
        }

        val heading = TextView(this).apply {
            text = "זיהוי מתקשר אופליין"
            textSize = 25f
        }

        val input = EditText(this).apply {
            hint = "הקלד מספר טלפון"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }

        val search = Button(this).apply {
            text = "חיפוש מספר"
        }

        result = TextView(this).apply {
            textSize = 18f
        }

        val roleButton = Button(this).apply {
            text = "הפעלת זיהוי שיחות נכנסות"
        }

        val count = TextView(this).apply {
            text = "רשומות במאגר: ${database.count()}"
        }

        search.setOnClickListener {

            val match = database.find(input.text.toString())

            result.text = if (match == null) {
                "לא נמצאה התאמה במאגר המקומי."
            } else {
                "שם: ${match.name}\n" +
                "קטגוריה: ${match.category}\n" +
                "מספר: ${match.phone}"
            }
        }

        roleButton.setOnClickListener {
            requestScreeningRole()
        }

        layout.addView(heading)
        layout.addView(input)
        layout.addView(search)
        layout.addView(result)
        layout.addView(roleButton)
        layout.addView(count)

        setContentView(layout)

        requestNotificationPermission()
    }

    private fun requestScreeningRole() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            val roleManager = getSystemService(RoleManager::class.java)

            if (
                roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            ) {

                startActivityForResult(
                    roleManager.createRequestRoleIntent(
                        RoleManager.ROLE_CALL_SCREENING
                    ),
                    100
                )
            } else {
                result.text = "התפקיד כבר פעיל או אינו זמין."
            }
        }
    }

    private fun requestNotificationPermission() {

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                101
            )
        }
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}
