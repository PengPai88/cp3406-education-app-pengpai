package au.edu.jcu.assessment.quizapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A completed quiz attempt persisted in the local Room database. */
@Entity(tableName = "quiz_results")
data class ResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val category: String,
    val difficulty: String,
    val total: Int,
    val correct: Int,
    val percentage: Int
)
