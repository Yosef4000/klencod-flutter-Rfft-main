package com.example

import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuestionType
import com.example.data.local.entity.QuestionWithAnswers
import com.example.data.repository.QuizGrader
import com.example.data.security.PasswordHasher
import com.example.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RafiqCoreLogicTest {

    @Test
    fun `quiz grader scores single choice true false and multiple choice accurately`() {
        val q1 = QuestionWithAnswers(
            question = QuestionEntity(
                id = 1L,
                quizId = 10L,
                questionText = "ما هي عاصمة التعليم؟",
                questionType = QuestionType.SINGLE_CHOICE.name,
                explanation = "تفسير 1"
            ),
            answers = listOf(
                AnswerEntity(id = 11L, questionId = 1L, answerText = "خيار أ", isCorrect = true),
                AnswerEntity(id = 12L, questionId = 1L, answerText = "خيار ب", isCorrect = false)
            )
        )
        val q2 = QuestionWithAnswers(
            question = QuestionEntity(
                id = 2L,
                quizId = 10L,
                questionText = "SQLite قاعدة بيانات محلية",
                questionType = QuestionType.TRUE_FALSE.name,
                explanation = "تفسير 2"
            ),
            answers = listOf(
                AnswerEntity(id = 21L, questionId = 2L, answerText = "صح", isCorrect = true),
                AnswerEntity(id = 22L, questionId = 2L, answerText = "خطأ", isCorrect = false)
            )
        )
        val q3 = QuestionWithAnswers(
            question = QuestionEntity(
                id = 3L,
                quizId = 10L,
                questionText = "اختر لغات البرمجة",
                questionType = QuestionType.MULTIPLE_CHOICE.name,
                explanation = "تفسير 3"
            ),
            answers = listOf(
                AnswerEntity(id = 31L, questionId = 3L, answerText = "Kotlin", isCorrect = true),
                AnswerEntity(id = 32L, questionId = 3L, answerText = "Dart", isCorrect = true),
                AnswerEntity(id = 33L, questionId = 3L, answerText = "HTML", isCorrect = false)
            )
        )

        val allCorrect = QuizGrader.evaluate(
            questions = listOf(q1, q2, q3),
            selectedAnswersByQuestion = mapOf(
                1L to setOf(11L),
                2L to setOf(21L),
                3L to setOf(31L, 32L)
            )
        )
        assertEquals(3, allCorrect.correctCount)
        assertEquals(100, allCorrect.percentage)

        // Partial selection on multiple choice should be marked incorrect
        val partialMulti = QuizGrader.evaluate(
            questions = listOf(q1, q2, q3),
            selectedAnswersByQuestion = mapOf(
                1L to setOf(11L),
                2L to setOf(22L),
                3L to setOf(31L)
            )
        )
        assertEquals(1, partialMulti.correctCount)
        assertEquals(33, partialMulti.percentage)
    }

    @Test
    fun `password hasher produces unique salts and verifies accurately`() {
        val h1 = PasswordHasher.hashPassword("Admin@2026".toCharArray())
        val h2 = PasswordHasher.hashPassword("Admin@2026".toCharArray())
        assertTrue(h1.saltBase64 != h2.saltBase64)
        assertTrue(PasswordHasher.verifyPassword("Admin@2026".toCharArray(), h1.hashBase64, h1.saltBase64))
        assertFalse(PasswordHasher.verifyPassword("WrongPass".toCharArray(), h1.hashBase64, h1.saltBase64))
    }

    @Test
    fun `format utils formats sizes and exam countdown labels`() {
        assertEquals("PDF", FormatUtils.formatFileSize(0L))
        assertEquals("512 B", FormatUtils.formatFileSize(512L))
        assertEquals("2 KB", FormatUtils.formatFileSize(2048L))
        assertEquals("1.0 MB", FormatUtils.formatFileSize(1024L * 1024L))

        val today = FormatUtils.startOfTodayMillis()
        assertEquals("اليوم", FormatUtils.daysUntilLabel(today))
        assertEquals("غداً", FormatUtils.daysUntilLabel(today + 86_400_000L))
        assertEquals("انتهى", FormatUtils.daysUntilLabel(today - 86_400_000L))
    }
}
