package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY createdAt DESC")
    fun observeAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    fun observeSubjectById(id: Long): Flow<SubjectEntity?>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getSubjectById(id: Long): SubjectEntity?

    @Query("SELECT COUNT(*) FROM subjects")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(subject: SubjectEntity): Long

    @Update
    suspend fun update(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)
}

@Dao
interface LectureDao {
    @Query("SELECT * FROM lectures ORDER BY createdAt DESC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE subjectId = :subjectId ORDER BY lectureNumber ASC, createdAt DESC")
    fun observeLecturesBySubject(subjectId: Long): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures WHERE id = :id")
    suspend fun getLectureById(id: Long): LectureEntity?

    @Query("SELECT COUNT(*) FROM lectures")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(lecture: LectureEntity): Long

    @Update
    suspend fun update(lecture: LectureEntity)

    @Delete
    suspend fun delete(lecture: LectureEntity)
}

@Dao
interface SummaryDao {
    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    fun observeAllSummaries(): Flow<List<SummaryEntity>>

    @Query("SELECT * FROM summaries WHERE subjectId = :subjectId ORDER BY createdAt DESC")
    fun observeSummariesBySubject(subjectId: Long): Flow<List<SummaryEntity>>

    @Query("SELECT * FROM summaries WHERE id = :id")
    suspend fun getSummaryById(id: Long): SummaryEntity?

    @Query("SELECT COUNT(*) FROM summaries")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(summary: SummaryEntity): Long

    @Update
    suspend fun update(summary: SummaryEntity)

    @Delete
    suspend fun delete(summary: SummaryEntity)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY examDateMillis ASC")
    fun observeAllExams(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE examDateMillis >= :fromMillis ORDER BY examDateMillis ASC")
    fun observeUpcomingExams(fromMillis: Long): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE subjectId = :subjectId ORDER BY examDateMillis ASC")
    fun observeExamsBySubject(subjectId: Long): Flow<List<ExamEntity>>

    @Query("SELECT COUNT(*) FROM exams")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(exam: ExamEntity): Long

    @Update
    suspend fun update(exam: ExamEntity)

    @Delete
    suspend fun delete(exam: ExamEntity)
}
