package com.subdomainfinder

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Interface for subdomain sources
 */
interface SubdomainSource {
    val name: String
    suspend fun getSubdomains(domain: String): Set<String>
}

/**
 * crt.sh Certificate Transparency source
 */
class CrtShSource : SubdomainSource {
    override val name = "crt.sh"

    override suspend fun getSubdomains(domain: String): Set<String> = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url("https://crt.sh/?q=%25.$domain&output=json")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val jsonArray = JSONArray(response.body?.string() ?: "[]")
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val nameValue = item.optString("name_value", "")
                        nameValue.split("\n").forEach { subdomain ->
                            val cleaned = subdomain.trim().lowercase()
                            if (cleaned.endsWith(domain) && cleaned.isNotEmpty()) {
                                subdomains.add(cleaned)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        subdomains
    }
}

/**
 * HackerTarget API source
 */
class HackerTargetSource : SubdomainSource {
    override val name = "HackerTarget"

    override suspend fun getSubdomains(domain: String): Set<String> = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url("https://api.hackertarget.com/hostsearch/?q=$domain")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val text = response.body?.string() ?: ""
                    text.lines().forEach { line ->
                        val parts = line.split(",")
                        if (parts.isNotEmpty()) {
                            val subdomain = parts[0].trim().lowercase()
                            if (subdomain.endsWith(domain) && subdomain.isNotEmpty()) {
                                subdomains.add(subdomain)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        subdomains
    }
}

/**
 * ThreatCrowd API source
 */
class ThreatCrowdSource : SubdomainSource {
    override val name = "ThreatCrowd"

    override suspend fun getSubdomains(domain: String): Set<String> = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url("https://www.threatcrowd.org/searchApi/v2/domain/report/?domain=$domain")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string() ?: "{}")
                    val subdomainsArray = json.optJSONArray("subdomains")
                    if (subdomainsArray != null) {
                        for (i in 0 until subdomainsArray.length()) {
                            val subdomain = subdomainsArray.getString(i).lowercase()
                            if (subdomain.isNotEmpty()) {
                                subdomains.add(subdomain)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        subdomains
    }
}

/**
 * AlienVault OTX source
 */
class AlienVaultSource : SubdomainSource {
    override val name = "AlienVault"

    override suspend fun getSubdomains(domain: String): Set<String> = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url("https://otx.alienvault.com/api/v1/indicators/domain/$domain/passive_dns")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string() ?: "{}")
                    val passiveDns = json.optJSONArray("passive_dns")
                    if (passiveDns != null) {
                        for (i in 0 until passiveDns.length()) {
                            val item = passiveDns.getJSONObject(i)
                            val hostname = item.optString("hostname", "").lowercase()
                            if (hostname.endsWith(domain) && hostname.isNotEmpty()) {
                                subdomains.add(hostname)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        subdomains
    }
}

/**
 * RapidDNS source (web scraping)
 */
class RapidDnsSource : SubdomainSource {
    override val name = "RapidDNS"

    override suspend fun getSubdomains(domain: String): Set<String> = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url("https://rapiddns.io/subdomain/$domain?full=1")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val html = response.body?.string() ?: ""
                    // Simple regex to extract subdomains from HTML
                    val regex = Regex("""([a-zA-Z0-9]([a-zA-Z0-9\-]{0,61}[a-zA-Z0-9])?\.)*$domain""")
                    regex.findAll(html).forEach { match ->
                        val subdomain = match.value.lowercase()
                        if (subdomain.isNotEmpty()) {
                            subdomains.add(subdomain)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        subdomains
    }
}
