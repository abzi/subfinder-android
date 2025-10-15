package com.subdomainfinder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var domainInput: TextInputEditText
    private lateinit var scanButton: MaterialButton
    private lateinit var progressBar: LinearProgressIndicator
    private lateinit var statusText: TextView
    private lateinit var resultsTitle: TextView
    private lateinit var exportButton: MaterialButton
    private lateinit var clearButton: MaterialButton
    private lateinit var resultsRecyclerView: RecyclerView

    private val subdomainFinder = SubdomainFinder()
    private val adapter = SubdomainAdapter()
    private var currentResults: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupListeners()
    }

    private fun initViews() {
        domainInput = findViewById(R.id.domainInput)
        scanButton = findViewById(R.id.scanButton)
        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)
        resultsTitle = findViewById(R.id.resultsTitle)
        exportButton = findViewById(R.id.exportButton)
        clearButton = findViewById(R.id.clearButton)
        resultsRecyclerView = findViewById(R.id.resultsRecyclerView)
    }

    private fun setupRecyclerView() {
        resultsRecyclerView.layoutManager = LinearLayoutManager(this)
        resultsRecyclerView.adapter = adapter
    }

    private fun setupListeners() {
        scanButton.setOnClickListener {
            val domain = domainInput.text.toString().trim()
            if (domain.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_domain, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startScan(domain)
        }

        exportButton.setOnClickListener {
            exportResults()
        }

        clearButton.setOnClickListener {
            clearResults()
        }
    }

    private fun startScan(domain: String) {
        // UI state: scanning
        scanButton.isEnabled = false
        progressBar.visibility = View.VISIBLE
        progressBar.isIndeterminate = true
        statusText.visibility = View.VISIBLE
        statusText.text = getString(R.string.scanning, domain)
        exportButton.visibility = View.GONE
        clearButton.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val result = subdomainFinder.findSubdomains(domain) { progress ->
                    runOnUiThread {
                        if (!progress.completed) {
                            statusText.text = "Querying ${progress.source}..."
                        }
                    }
                }

                // Update UI with results
                runOnUiThread {
                    displayResults(result)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(
                        this@MainActivity,
                        R.string.error_scan_failed,
                        Toast.LENGTH_LONG
                    ).show()
                    resetUI()
                }
            }
        }
    }

    private fun displayResults(result: SubdomainFinder.ScanResult) {
        currentResults = result.subdomains.sorted()
        adapter.submitList(currentResults)

        resultsTitle.text = getString(R.string.results_count, result.subdomains.size)
        statusText.text = getString(
            R.string.scan_complete,
            result.subdomains.size,
            result.totalTime / 1000.0
        )

        if (currentResults.isNotEmpty()) {
            exportButton.visibility = View.VISIBLE
            clearButton.visibility = View.VISIBLE
        }

        progressBar.visibility = View.GONE
        scanButton.isEnabled = true
    }

    private fun exportResults() {
        if (currentResults.isEmpty()) {
            return
        }

        try {
            val fileName = "subdomains_${System.currentTimeMillis()}.txt"
            val file = File(cacheDir, fileName)

            file.bufferedWriter().use { writer ->
                currentResults.forEach { subdomain ->
                    writer.write(subdomain)
                    writer.newLine()
                }
            }

            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Export Subdomains"))

            Toast.makeText(
                this,
                getString(R.string.export_success, fileName),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun clearResults() {
        currentResults = emptyList()
        adapter.submitList(emptyList())
        resultsTitle.text = getString(R.string.results_count, 0)
        exportButton.visibility = View.GONE
        clearButton.visibility = View.GONE
        statusText.visibility = View.GONE
    }

    private fun resetUI() {
        progressBar.visibility = View.GONE
        statusText.visibility = View.GONE
        scanButton.isEnabled = true
    }
}
