package net.k1lllagt.numerology.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A saved person — "me", a family member, friend, pet, or business name.
 *
 * [birthDate] is stored as an ISO-8601 string ("YYYY-MM-DD") or empty string
 * when only a name analysis was saved (no birth date).
 */
@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val birthDate: String,       // "YYYY-MM-DD" or ""
    val isMe: Boolean = false,
    val system: String = "PYTHAGOREAN",   // NumerologySystem name
    val yRule: String = "AUTO",           // YRule name
    val createdAt: Long = System.currentTimeMillis(),
)
