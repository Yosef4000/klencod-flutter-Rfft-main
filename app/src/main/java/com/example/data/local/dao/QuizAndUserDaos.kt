package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuestionWithAnswers
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.QuizWithDetails
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Transaction
    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun observeAllQuizzesWithDetails(): Flow<List<QuizWithDetails>>

    @Transaction
    @Query("SELECT * FROM quizzes WHERE subjectId = :subjectId ORDER BY createdAt DESC")
    fun observeQuizzesBySubject(subjectId: Long): Flow<List<QuizWithDetails>>

    @Transaction
    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    fun observeQuizWithDetails(quizId: Long): Flow<QuizWithDetails?>

    @Transaction
    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY orderIndex ASC, id ASC")
    fun observeQuestionsForQuiz(quizId: Long): Flow<List<QuestionWithAnswers>>

    @Query("SELECT COUNT(*) FROM quizzes")
    fun observeQuizCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions")
    fun observeQuestionCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Update
    suspend fun updateQuiz(quiz: QuizEntity)

    @Delete
    suspend fun deleteQuiz(quiz: QuizEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAnswers(answers: List<AnswerEntity>)

    @Query("DELETE FROM answers WHERE questionId = :questionId")
    suspend fun deleteAnswersByQuestionId(questionId: Long)

    @Transaction
    suspend fun insertQuestionWithAnswers(question: QuestionEntity, answers: List<AnswerEntity>): Long {
        val questionId = insertQuestion(question)
        insertAnswers(answers.map { it.copy(questionId = questionId) })
        return questionId
    }

    @Transaction
    suspend fun updateQuestionWithAnswers(question: QuestionEntity, answers: List<AnswerEntity>) {
        updateQuestion(question)
        deleteAnswersByQuestionId(question.id)
        insertAnswers(answers.map { it.copy(id = 0, questionId = question.id) })
    }

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC")
    fun observeAllResults(): Flow<List<QuizResultEntity>>

    @Query("SELECT COUNT(*) FROM quiz_results")
    fun observeResultCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertResult(result: QuizResultEntity): Long

    @Query("DELETE FROM quiz_results")
    suspend fun clearAllResults()
}

@Dao
interface FavoriteDownloadDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE itemType = :itemType AND itemId = :itemId LIMIT 1")
    suspend fun findFavorite(itemType: String, itemId: Long): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity): Long

    @Query("DELETE FROM favorites WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun deleteFavorite(itemType: String, itemId: Long)

    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC")
    fun observeAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE itemType = :itemType AND itemId = :itemId LIMIT 1")
    suspend fun findDownload(itemType: String, itemId: Long): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity): Long

    @Query("DELETE FROM downloads WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun deleteDownload(itemType: String, itemId: Long)
}

@Dao
interface UserDao {
    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}
