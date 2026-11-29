package au.edu.jcu.assessment.quizapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Key-value user preference stored locally. */
@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String
)
