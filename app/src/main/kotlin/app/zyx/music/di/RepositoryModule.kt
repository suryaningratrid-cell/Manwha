package app.zyx.music.di

import app.zyx.music.data.repository.AccountRepository
import app.zyx.music.data.repository.AccountRepositoryImpl
import app.zyx.music.data.repository.SettingsRepository
import app.zyx.music.data.repository.SettingsRepositoryImpl
import app.zyx.music.downloads.DownloadRepository
import app.zyx.music.downloads.Media3DownloadRepository
import app.zyx.music.lyrics.language.LyricsTranslationUseCase
import app.zyx.music.lyrics.language.LyricsTranslationUseCaseImpl
import app.zyx.music.repository.LyricsRepository
import app.zyx.music.repository.LyricsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindLyricsRepository(
        impl: LyricsRepositoryImpl
    ): LyricsRepository

    @Binds
    @Singleton
    abstract fun bindLyricsTranslationUseCase(
        impl: LyricsTranslationUseCaseImpl
    ): LyricsTranslationUseCase

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        impl: Media3DownloadRepository
    ): DownloadRepository
}