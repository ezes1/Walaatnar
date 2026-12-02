package com.walaatnar.inventory

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

class UserAccess(context: Context) {

    private val db = InventoryDb(context)

    fun createPermissionsTable() {
        db.writableDatabase.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_permissions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                can_view_inventory INTEGER NOT NULL DEFAULT 1,
                can_manage_purchases INTEGER NOT NULL DEFAULT 0,
                can_stock_out INTEGER NOT NULL DEFAULT 0,
                can_manage_users INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    fun addUser(
        username: String,
        fullName: String,
        password: String,
        role: String
    ): Boolean {
        if (username.isBlank() || fullName.isBlank() || password.isBlank()) {
            return false
        }

        return try {
            val values = ContentValues().apply {
                put("username", username.trim())
                put("full_name", fullName.trim())
                put("pin_code", password)
                put("role", role)
                put("is_active", 1)
            }

            db.writableDatabase.insertOrThrow(
                "app_users",
                null,
                values
            )

            true
        } catch (e: Exception) {
            false
        }
    }

    fun changePassword(
        username: String,
        oldPassword: String,
        newPassword: String
    ): Boolean {
        if (newPassword.isBlank()) return false

        val database = db.writableDatabase

        val values = ContentValues().apply {
            put("pin_code", newPassword)
        }

        val changed = database.update(
            "app_users",
            values,
            "username=? AND pin_code=?",
            arrayOf(username, oldPassword)
        )

        return changed > 0
    }

    fun setPermissions(
        username: String,
        viewInventory: Boolean,
        managePurchases: Boolean,
        stockOut: Boolean,
        manageUsers: Boolean
    ) {
        createPermissionsTable()

        val values = ContentValues().apply {
            put("username", username)
            put("can_view_inventory", if (viewInventory) 1 else 0)
            put("can_manage_purchases", if (managePurchases) 1 else 0)
            put("can_stock_out", if (stockOut) 1 else 0)
            put("can_manage_users", if (manageUsers) 1 else 0)
        }

        db.writableDatabase.insertWithOnConflict(
            "user_permissions",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun hasPermission(
        username: String,
        permission: String
    ): Boolean {
        if (username == "admin") return true

        createPermissionsTable()

        val allowedColumns = setOf(
            "can_view_inventory",
            "can_manage_purchases",
            "can_stock_out",
            "can_manage_users"
        )

        if (permission !in allowedColumns) return false

        db.readableDatabase.rawQuery(
            "SELECT $permission FROM user_permissions WHERE username=?",
            arrayOf(username)
        ).use {
            return it.moveToFirst() && it.getInt(0) == 1
        }
    }

    fun setUserActive(
        username: String,
        active: Boolean
    ): Boolean {
        val values = ContentValues().apply {
            put("is_active", if (active) 1 else 0)
        }

        return db.writableDatabase.update(
            "app_users",
            values,
            "username=? AND username!='admin'",
            arrayOf(username)
        ) > 0
    }

    fun users(): List<String> {
        val result = mutableListOf<String>()

        db.readableDatabase.rawQuery(
            "SELECT username || ' - ' || full_name || ' (' || role || ')' FROM app_users ORDER BY full_name",
            null
        ).use {
            while (it.moveToNext()) {
                result.add(it.getString(0))
            }
        }

        return result
    }
}
