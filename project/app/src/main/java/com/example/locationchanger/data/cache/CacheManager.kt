package com.example.locationchanger.data.cache

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

private val Context.cacheDataStore by preferencesDataStore(name = "cache_data")

@Singleton
class CacheManager @Inject constructor(
    private val context: Context,
    private val json: Json
) {
    
    private val memoryCache = ConcurrentHashMap<String, CacheEntry<Any>>()
    
    private val dataStore: DataStore<Preferences> = context.cacheDataStore
    
    suspend fun <T> get(
        key: String,
        clazz: Class<T>,
        policy: CachePolicy = CachePolicy.MEMORY_AND_DISK
    ): T? {
        return when (policy) {
            CachePolicy.NO_CACHE -> null
            CachePolicy.MEMORY_ONLY -> getFromMemory(key, clazz)
            CachePolicy.DISK_ONLY -> getFromDisk(key, clazz)
            CachePolicy.MEMORY_AND_DISK -> {
                getFromMemory(key, clazz) ?: getFromDisk(key, clazz)?.also {
                    putToMemory(key, it, Long.MAX_VALUE)
                }
            }
        }
    }
    
    suspend fun <T> put(
        key: String,
        value: T,
        policy: CachePolicy = CachePolicy.MEMORY_AND_DISK,
        expireTime: Long = Long.MAX_VALUE
    ) {
        when (policy) {
            CachePolicy.NO_CACHE -> {}
            CachePolicy.MEMORY_ONLY -> putToMemory(key, value, expireTime)
            CachePolicy.DISK_ONLY -> putToDisk(key, value)
            CachePolicy.MEMORY_AND_DISK -> {
                putToMemory(key, value, expireTime)
                putToDisk(key, value)
            }
        }
    }
    
    suspend fun remove(key: String, policy: CachePolicy = CachePolicy.MEMORY_AND_DISK) {
        when (policy) {
            CachePolicy.NO_CACHE -> {}
            CachePolicy.MEMORY_ONLY -> memoryCache.remove(key)
            CachePolicy.DISK_ONLY -> removeFromDisk(key)
            CachePolicy.MEMORY_AND_DISK -> {
                memoryCache.remove(key)
                removeFromDisk(key)
            }
        }
    }
    
    suspend fun clear(policy: CachePolicy = CachePolicy.MEMORY_AND_DISK) {
        when (policy) {
            CachePolicy.NO_CACHE -> {}
            CachePolicy.MEMORY_ONLY -> memoryCache.clear()
            CachePolicy.DISK_ONLY -> clearDisk()
            CachePolicy.MEMORY_AND_DISK -> {
                memoryCache.clear()
                clearDisk()
            }
        }
    }
    
    suspend fun isExpired(key: String): Boolean {
        val entry = memoryCache[key]
        return entry == null || (entry.expireTime != Long.MAX_VALUE && System.currentTimeMillis() > entry.expireTime)
    }
    
    fun getSize(): Int {
        return memoryCache.size
    }
    
    private fun <T> getFromMemory(key: String, clazz: Class<T>): T? {
        val entry = memoryCache[key]
        if (entry == null) return null
        
        if (entry.expireTime != Long.MAX_VALUE && System.currentTimeMillis() > entry.expireTime) {
            memoryCache.remove(key)
            return null
        }
        
        @Suppress("UNCHECKED_CAST")
        return if (clazz.isInstance(entry.value)) {
            entry.value as T
        } else {
            null
        }
    }
    
    private fun <T> putToMemory(key: String, value: T, expireTime: Long) {
        memoryCache[key] = CacheEntry(value as Any, expireTime)
    }
    
    private suspend fun <T> getFromDisk(key: String, clazz: Class<T>): T? {
        return try {
            val preferencesKey = stringPreferencesKey(key)
            val jsonString = dataStore.data.map { it[preferencesKey] }.first()
            if (jsonString != null) {
                @Suppress("UNCHECKED_CAST")
                when (clazz) {
                    String::class.java -> json.decodeFromString<String>(jsonString) as T
                    Int::class.java -> json.decodeFromString<Int>(jsonString) as T
                    Long::class.java -> json.decodeFromString<Long>(jsonString) as T
                    Double::class.java -> json.decodeFromString<Double>(jsonString) as T
                    Float::class.java -> json.decodeFromString<Float>(jsonString) as T
                    Boolean::class.java -> json.decodeFromString<Boolean>(jsonString) as T
                    else -> null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private suspend fun <T> putToDisk(key: String, value: T) {
        try {
            val preferencesKey = stringPreferencesKey(key)
            val jsonString = when (value) {
                is String -> json.encodeToString(value)
                is Int -> json.encodeToString(value)
                is Long -> json.encodeToString(value)
                is Double -> json.encodeToString(value)
                is Float -> json.encodeToString(value)
                is Boolean -> json.encodeToString(value)
                else -> return
            }
            dataStore.edit { it[preferencesKey] = jsonString }
        } catch (e: Exception) {
            // 忽略序列化错误
        }
    }
    
    private suspend fun removeFromDisk(key: String) {
        try {
            val preferencesKey = stringPreferencesKey(key)
            dataStore.edit { it.remove(preferencesKey) }
        } catch (e: Exception) {
            // 忽略错误
        }
    }
    
    private suspend fun clearDisk() {
        try {
            dataStore.edit { it.clear() }
        } catch (e: Exception) {
            // 忽略错误
        }
    }
    
    private data class CacheEntry<T>(
        val value: T,
        val expireTime: Long
    )
}
