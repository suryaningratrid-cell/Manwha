/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.database.DatabaseProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheSpan
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.ContentMetadataMutations
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import app.zyx.music.constants.MaxCanvasCacheSizeKey
import app.zyx.music.constants.MaxSongCacheSizeKey
import app.zyx.music.data.repository.UpdateRepositoryImpl
import app.zyx.music.db.InternalDatabase
import app.zyx.music.db.MusicDatabase
import app.zyx.music.domain.repository.UpdateRepository
import app.zyx.music.storage.StorageFolderKind
import app.zyx.music.storage.StorageLocationRepository
import app.zyx.music.ui.player.CanvasArtworkPlaybackCache
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.get
import java.io.File
import java.util.NavigableSet
import java.util.TreeSet
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PlayerCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DownloadCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CanvasCache

private class LazyCache(
    private val create: () -> SimpleCache,
) : Cache {
    private val lock = Any()

    @Volatile private var cache: SimpleCache? = null

    private fun delegateLocked(): SimpleCache = cache ?: create().also { cache = it }

    private inline fun <T> withDelegate(block: (SimpleCache) -> T): T =
        synchronized(lock) {
            block(delegateLocked())
        }

    override fun addListener(
        key: String,
        listener: Cache.Listener,
    ) = withDelegate { cache -> cache.addListener(key, listener) }

    override fun removeListener(
        key: String,
        listener: Cache.Listener,
    ) = withDelegate { cache -> cache.removeListener(key, listener) }

    override fun getCachedSpans(key: String): NavigableSet<CacheSpan> = withDelegate { cache -> cache.getCachedSpans(key) }

    override fun getKeys(): NavigableSet<String> = withDelegate { cache -> TreeSet(cache.keys) }

    override fun getCacheSpace(): Long = withDelegate { cache -> cache.cacheSpace }

    override fun getUid(): Long = withDelegate { cache -> cache.uid }

    override fun getCachedLength(
        key: String,
        position: Long,
        length: Long,
    ): Long = withDelegate { cache -> cache.getCachedLength(key, position, length) }

    override fun getCachedBytes(
        key: String,
        position: Long,
        length: Long,
    ): Long = withDelegate { cache -> cache.getCachedBytes(key, position, length) }

    override fun applyContentMetadataMutations(
        key: String,
        mutations: ContentMetadataMutations,
    ) = withDelegate { cache -> cache.applyContentMetadataMutations(key, mutations) }

    override fun getContentMetadata(key: String): ContentMetadata = withDelegate { cache -> cache.getContentMetadata(key) }

    override fun startReadWrite(
        key: String,
        position: Long,
        length: Long,
    ): CacheSpan = withDelegate { cache -> cache.startReadWrite(key, position, length) }

    override fun startReadWriteNonBlocking(
        key: String,
        position: Long,
        length: Long,
    ): CacheSpan? = withDelegate { cache -> cache.startReadWriteNonBlocking(key, position, length) }

    override fun startFile(
        key: String,
        position: Long,
        maxLength: Long,
    ): File = withDelegate { cache -> cache.startFile(key, position, maxLength) }

    override fun commitFile(
        file: File,
        length: Long,
    ) = withDelegate { cache -> cache.commitFile(file, length) }

    override fun releaseHoleSpan(holeSpan: CacheSpan) = withDelegate { cache -> cache.releaseHoleSpan(holeSpan) }

    override fun removeSpan(span: CacheSpan) = withDelegate { cache -> cache.removeSpan(span) }

    override fun removeResource(key: String) = withDelegate { cache -> cache.removeResource(key) }

    override fun isCached(
        key: String,
        position: Long,
        length: Long,
    ): Boolean = withDelegate { cache -> cache.isCached(key, position, length) }

    override fun release() {
        synchronized(lock) {
            cache?.release()
            cache = null
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.dataStore

    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): MusicDatabase = InternalDatabase.newInstance(context)

    @Singleton
    @Provides
    fun provideDatabaseProvider(
        @ApplicationContext context: Context,
    ): DatabaseProvider = StandaloneDatabaseProvider(context)

    @Singleton
    @Provides
    @PlayerCache
    fun providePlayerCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            val cacheSize = context.dataStore.get(MaxSongCacheSizeKey, 1024)
            val evictor =
                when (cacheSize) {
                    -1 -> NoOpCacheEvictor()
                    else -> LeastRecentlyUsedCacheEvictor(cacheSizeMegabytesToBytes(cacheSize))
                }
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.SONG_CACHE),
                evictor,
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    @DownloadCache
    fun provideDownloadCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.DOWNLOADS),
                NoOpCacheEvictor(),
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    @CanvasCache
    fun provideCanvasCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            val cacheSize = context.dataStore.get(MaxCanvasCacheSizeKey, CanvasArtworkPlaybackCache.DEFAULT_MAX_SIZE_MEGABYTES)
            val evictor =
                when (cacheSize) {
                    -1 -> NoOpCacheEvictor()
                    else -> LeastRecentlyUsedCacheEvictor(cacheSizeMegabytesToBytes(cacheSize))
                }
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.CANVAS_CACHE),
                evictor,
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    fun provideUpdateRepository(
        impl: UpdateRepositoryImpl
    ): UpdateRepository = impl

    @Singleton
    @Provides
    fun provideFlacConfig(@ApplicationContext context: Context): app.zyx.music.flaccore.FlacConfig {
        return app.zyx.music.lossless.FlacConfigImpl(context)
    }

    @Singleton
    @Provides
    fun provideFlacKvStore(@ApplicationContext context: Context): app.zyx.music.flaccore.FlacKvStore {
        return app.zyx.music.lossless.FlacKvStoreImpl(context)
    }

    @Singleton
    @Provides
    fun provideQbdlxSigner(): app.zyx.music.flaccore.qbdlx.QbdlxSigner {
        return app.zyx.music.flaccore.qbdlx.QbdlxSigner()
    }

    @Singleton
    @Provides
    fun provideQbdlxCredentialStore(
        config: app.zyx.music.flaccore.FlacConfig,
        kvStore: app.zyx.music.flaccore.FlacKvStore
    ): app.zyx.music.flaccore.qbdlx.QbdlxCredentialStore {
        return app.zyx.music.flaccore.qbdlx.QbdlxCredentialStore(
            config = config,
            kvStore = kvStore,
            poolProvider = app.zyx.music.flaccore.qbdlx.QbdlxPoolProvider { config.qbdlxTokenPool() }
        )
    }

    @Singleton
    @Provides
    fun provideQbdlxApiClient(
        config: app.zyx.music.flaccore.FlacConfig,
        signer: app.zyx.music.flaccore.qbdlx.QbdlxSigner,
        credentialStore: app.zyx.music.flaccore.qbdlx.QbdlxCredentialStore
    ): app.zyx.music.flaccore.qbdlx.QbdlxApiClient {
        val sharedClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        return app.zyx.music.flaccore.qbdlx.QbdlxApiClient(
            config = config,
            sharedClient = sharedClient,
            signer = signer,
            signingResolver = credentialStore
        )
    }

    @Singleton
    @Provides
    fun provideAggregatorRateLimiter(): app.zyx.music.flaccore.ratelimit.AggregatorRateLimiter {
        return app.zyx.music.flaccore.ratelimit.AggregatorRateLimiter()
    }

    @Singleton
    @Provides
    fun provideQbdlxQobuzSource(
        apiClient: app.zyx.music.flaccore.qbdlx.QbdlxApiClient,
        credentialStore: app.zyx.music.flaccore.qbdlx.QbdlxCredentialStore,
        rateLimiter: app.zyx.music.flaccore.ratelimit.AggregatorRateLimiter,
        config: app.zyx.music.flaccore.FlacConfig
    ): app.zyx.music.flaccore.qbdlx.QbdlxQobuzSource {
        return app.zyx.music.flaccore.qbdlx.QbdlxQobuzSource(
            apiClient = apiClient,
            credentialStore = credentialStore,
            rateLimiter = rateLimiter,
            config = config
        )
    }

    @Singleton
    @Provides
    fun provideQbdlxStreamResolver(source: app.zyx.music.flaccore.qbdlx.QbdlxQobuzSource): app.zyx.music.flaccore.streaming.QbdlxStreamResolver {
        return app.zyx.music.flaccore.streaming.QbdlxStreamResolver(source)
    }

    @Singleton
    @Provides
    fun provideMonochromeConfig(@ApplicationContext context: Context): app.zyx.music.flaccore.monochrome.MonochromeConfig {
        return app.zyx.music.lossless.MonochromeConfigImpl(context)
    }

    @Singleton
    @Provides
    fun provideMonoHttpClient(): app.zyx.music.flaccore.monochrome.MonoHttpClient {
        val client = okhttp3.OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        return app.zyx.music.lossless.MonoHttpClientImpl(client)
    }

    @Singleton
    @Provides
    fun provideMonochromeServers(
        kvStore: app.zyx.music.flaccore.FlacKvStore,
        config: app.zyx.music.flaccore.monochrome.MonochromeConfig,
    ): app.zyx.music.flaccore.monochrome.MonochromeServers {
        return app.zyx.music.flaccore.monochrome.MonochromeServers(
            kvStore = kvStore,
            config = config,
        )
    }

    @Singleton
    @Provides
    fun provideMonochromeSource(
        servers: app.zyx.music.flaccore.monochrome.MonochromeServers,
        httpClient: app.zyx.music.flaccore.monochrome.MonoHttpClient,
    ): app.zyx.music.flaccore.monochrome.MonochromeSource {
        return app.zyx.music.flaccore.monochrome.MonochromeSource(
            servers = servers,
            httpClient = httpClient,
        )
    }

    @Singleton
    @Provides
    fun provideMonochromeStreamResolver(
        source: app.zyx.music.flaccore.monochrome.MonochromeSource,
        config: app.zyx.music.flaccore.monochrome.MonochromeConfig,
    ): app.zyx.music.flaccore.streaming.MonochromeStreamResolver {
        return app.zyx.music.flaccore.streaming.MonochromeStreamResolver(
            source = source,
            config = config,
        )
    }

    @Singleton
    @Provides
    fun provideAddonConfigStore(
        impl: app.zyx.music.lossless.AddonConfigStoreImpl,
    ): app.zyx.music.addons.AddonConfigStore = impl

    @Singleton
    @Provides
    fun provideAddonManager(
        store: app.zyx.music.addons.AddonConfigStore,
    ): app.zyx.music.addons.AddonManager {
        return app.zyx.music.addons.AddonManager(configStore = store)
    }

    @Singleton
    @Provides
    fun provideFlacStreamRegistry(
        qbdlxResolver: app.zyx.music.flaccore.streaming.QbdlxStreamResolver,
        monochromeResolver: app.zyx.music.flaccore.streaming.MonochromeStreamResolver,
        monochromeConfig: app.zyx.music.flaccore.monochrome.MonochromeConfig,
        addonManager: app.zyx.music.addons.AddonManager,
    ): app.zyx.music.flaccore.streaming.FlacStreamRegistry {
        return app.zyx.music.flaccore.streaming.FlacStreamRegistry(
            qbdlx = { q, ql -> qbdlxResolver.resolve(q, ql) },
            monochrome = { q, ql -> monochromeResolver.resolve(q, ql) },
            providerOrder = { monochromeConfig.providerOrder() },
            dynamicResolvers = { addonManager.getResolvers() },
        )
    }

    @Singleton
    @Provides
    fun provideLosslessStreamResolver(
        registry: app.zyx.music.flaccore.streaming.FlacStreamRegistry
    ): app.zyx.music.playback.resolvers.LosslessStreamResolver {
        return app.zyx.music.lossless.FlacCoreLosslessStreamResolver(registry)
    }
}


private const val CacheSizeBytesPerMegabyte = 1024L * 1024L

private fun cacheSizeMegabytesToBytes(sizeMegabytes: Int): Long = sizeMegabytes.toLong().coerceAtLeast(0L) * CacheSizeBytesPerMegabyte
