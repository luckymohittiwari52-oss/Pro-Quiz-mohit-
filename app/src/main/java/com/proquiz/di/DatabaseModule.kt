package com.proquiz.di

import android.content.Context
import com.proquiz.data.db.QuizDatabase
import com.proquiz.data.db.QuizDao
import com.proquiz.data.db.QuestionDao
import com.proquiz.data.db.UserAnswerDao
import com.proquiz.data.db.QuizAttemptDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideQuizDatabase(
        @ApplicationContext context: Context
    ): QuizDatabase {
        return QuizDatabase.getDatabase(context)
    }

    @Singleton
    @Provides
    fun provideQuizDao(database: QuizDatabase): QuizDao {
        return database.quizDao()
    }

    @Singleton
    @Provides
    fun provideQuestionDao(database: QuizDatabase): QuestionDao {
        return database.questionDao()
    }

    @Singleton
    @Provides
    fun provideUserAnswerDao(database: QuizDatabase): UserAnswerDao {
        return database.userAnswerDao()
    }

    @Singleton
    @Provides
    fun provideQuizAttemptDao(database: QuizDatabase): QuizAttemptDao {
        return database.quizAttemptDao()
    }
}
