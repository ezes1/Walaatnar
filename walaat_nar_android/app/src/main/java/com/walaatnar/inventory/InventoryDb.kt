
package com.walaatnar.inventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

data class UserPermissions(
    val inventory: Boolean = false,
    val purchases: Boolean = false,
    val stockOut: Boolean = false,
    val manageUsers: Boolean = false
)

data class AppUser(
    val username: String,
    val fullName: String,
    val role: String,
    val active: Boolean
)

class UserAccess(context: Context) {

    private val db: SQLiteDatabase =
        context.openOrCreateDatabase("walaat_nar.db", Context.MODE_PRIVATE, null)

    init {
        createPermissionsTable()
    }

    private fun createPermissionsTable() {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_permissions (
                username TEXT PRIMARY KEY,
                can_inventory INTEGER NOT NULL DEFAULT 0,
                can_purchases INTEGER NOT NULL DEFAULT 0,
                can_stock_out INTEGER NOT NULL DEFAULT 0,
                can_manage_users INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT OR IGNORE INTO user_permissions
            (username, can_inventory, can_purchases, can_stock_out, can_manage_users)
            SELECT username,
                CASE WHEN role = 'مدير النظام' THEN 1 ELSE 1 END,
                CASE WHEN role IN ('مدير النظام','محاسب') THEN 1 ELSE 0 END,
                CASE WHEN role IN ('مدير النظام','أمين مستودع') THEN 1 ELSE 0 END,
                CASE WHEN role = 'مدير النظام' THEN 1 ELSE 0 END
            FROM app_users
            """.trimIndent()
        )
    }

    fun permissions(username: String): UserPermissions {
        if (username == "admin") {
            return UserPermissions(true, true, true, true)
        }

        db.rawQuery(
            """
            SELECT can_inventory, can_purchases,
                   can_stock_out, can_manage_users
            FROM user_permissions WHERE username = ?
            """.trimIndent(),
            arrayOf(username)
        ).use { c ->
            if (c.moveToFirst()) {
                return UserPermissions(
                    c.getInt(0) == 1,
                    c.getInt(1) == 1,
                    c.getInt(2) == 1,
                    c.getInt(3) == 1
                )
            }
        }

        return UserPermissions()
    }

    fun can(username: String, permission: String): Boolean {
        if (username == "admin") return true

        val p = permissions(username)

        return when (permission) {
            "inventory" -> p.inventory
            "purchases" -> p.purchases
            "stock_out" -> p.stockOut
            "manage_users" -> p.manageUsers
            else -> false
        }
    }

    fun users(): List<AppUser> {
        val result = mutableListOf<AppUser>()

        db.rawQuery(
            """
            SELECT username, full_name, role, is_active
            FROM app_users ORDER BY full_name
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    AppUser(
                        c.getString(0),
                        c.getString(1),
                        c.getString(2),
                        c.getInt(3) == 1
                    )
                )
            }
        }

        return result
    }

    fun addUser(
        username: String,
        fullName: String,
        pin: String,
        role: String,
        permissions: UserPermissions
    ): Boolean {
        if (username.isBlank() || fullName.isBlank() || pin.isBlank()) {
            return false
        }

        if (username == "admin") return false

        db.beginTransaction()
        try {
            val user = ContentValues().apply {
                put("username", username.trim())
                put("full_name", fullName.trim())
                put("pin_code", pin)
                put("role", role)
                put("is_active", 1)
            }

            db.insertOrThrow("app_users", null, user)

            val access = ContentValues().apply {
                put("username", username.trim())
                put("can_inventory", if (permissions.inventory) 1 else 0)
                put("can_purchases", if (permissions.purchases) 1 else 0)
                put("can_stock_out", if (permissions.stockOut) 1 else 0)
                put("can_manage_users", if (permissions.manageUsers) 1 else 0)
            }

            db.insertOrThrow("user_permissions", null, access)
            db.setTransactionSuccessful()
            return true
        } catch (_: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun changePin(
        username: String,
        oldPin: String,
        newPin: String
    ): Boolean {
        if (newPin.isBlank()) return false

        val values = ContentValues().apply {
            put("pin_code", newPin)
        }

        return db.update(
            "app_users",
            values,
            "username = ? AND pin_code = ? AND is_active = 1",
            arrayOf(username, oldPin)
        ) > 0
    }

    fun updatePermissions(
        username: String,
        permissions: UserPermissions
    ): Boolean {
        if (username == "admin") return false

        val values = ContentValues().apply {
            put("can_inventory", if (permissions.inventory) 1 else 0)
            put("can_purchases", if (permissions.purchases) 1 else 0)
            put("can_stock_out", if (permissions.stockOut) 1 else 0)
            put("can_manage_users", if (permissions.manageUsers) 1 else 0)
        }

        return db.update(
            "user_permissions",
            values,
            "username = ?",
            arrayOf(username)
        ) > 0
    }

    fun setUserActive(username: String, active: Boolean): Boolean {
        if (username == "admin") return false

        val values = ContentValues().apply {
            put("is_active", if (active) 1 else 0)
        }

        return db.update(
            "app_users",
            values,
            "username = ?",
            arrayOf(username)
        ) > 0
    }

    fun close() {
        db.close()
    }
}
