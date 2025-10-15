package com.subdomainfinder

import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Main subdomain finder engine
 */
class SubdomainFinder {

    private val sources = listOf(
        CrtShSource(),
        HackerTargetSource(),
        ThreatCrowdSource(),
        AlienVaultSource(),
        RapidDnsSource()
    )

    data class ScanProgress(
        val source: String,
        val completed: Boolean,
        val subdomainsFound: Int
    )

    data class ScanResult(
        val domain: String,
        val subdomains: Set<String>,
        val sourcesUsed: Int,
        val totalTime: Long
    )

    suspend fun findSubdomains(
        domain: String,
        progressCallback: ((ScanProgress) -> Unit)? = null
    ): ScanResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val allSubdomains = ConcurrentHashMap.newKeySet<String>()

        // Run all sources in parallel
        sources.map { source ->
            async {
                try {
                    progressCallback?.invoke(
                        ScanProgress(source.name, false, 0)
                    )

                    val subdomains = source.getSubdomains(domain)
                    allSubdomains.addAll(subdomains)

                    progressCallback?.invoke(
                        ScanProgress(source.name, true, subdomains.size)
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    progressCallback?.invoke(
                        ScanProgress(source.name, true, 0)
                    )
                }
            }
        }.awaitAll()

        val totalTime = System.currentTimeMillis() - startTime

        ScanResult(
            domain = domain,
            subdomains = allSubdomains.toSet(),
            sourcesUsed = sources.size,
            totalTime = totalTime
        )
    }

    fun getAvailableSources(): List<String> {
        return sources.map { it.name }
    }
}
