package com.nammashasane.ui.story

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.nammashasane.R
import com.nammashasane.databinding.ActivityStoryBinding
import com.nammashasane.model.Inscription
import com.nammashasane.viewmodel.InscriptionViewModel

class StoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoryBinding
    private val viewModel: InscriptionViewModel by viewModels()

    private var isKannada = false
    private var currentInscription: Inscription? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val inscriptionId = intent.getStringExtra("inscription_id")

        if (inscriptionId == null) {
            Toast.makeText(this, "No inscription selected", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
        loadInscription(inscriptionId)
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnToggleLanguage.setOnClickListener {
            isKannada = !isKannada
            currentInscription?.let { displayContent(it) }
            updateLanguageButton()
        }

        binding.btnShare.setOnClickListener {
            shareStory()
        }

        binding.scrollView.setBackgroundColor(ContextCompat.getColor(this, R.color.parchment_light))
    }

    private fun loadInscription(id: String) {
        val inscription = viewModel.getInscriptionById(id)
        if (inscription != null) {
            currentInscription = inscription
            displayContent(inscription)
            updateLanguageButton()
        } else {
            Toast.makeText(this, "Inscription not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun displayContent(inscription: Inscription) {
        binding.tvTitle.text = if (isKannada) inscription.titleKannada else inscription.title
        binding.tvTitle.setTypeface(null, Typeface.BOLD)

        binding.tvDynasty.text = getString(R.string.dynasty) + ": ${inscription.dynasty}"
        binding.tvRuler.text = getString(R.string.ruler) + ": ${inscription.ruler}"
        binding.tvDate.text = getString(R.string.date) + ": ${inscription.date}"
        binding.tvType.text = getString(R.string.type) + ": ${inscription.type}"
        binding.tvLocation.text = getString(R.string.location) + ": ${inscription.location}"

        binding.tvOriginalText.text = inscription.originalText
        binding.tvOriginalText.visibility = if (inscription.originalText.isNotEmpty()) View.VISIBLE else View.GONE

        val translation = if (isKannada) inscription.translationKannada else inscription.translationEnglish
        binding.tvTranslation.text = translation

        binding.tvHistoricalContext.text = inscription.historicalContext

        binding.tvAiIndicator.text = getString(R.string.ai_generated)
        binding.tvAiIndicator.visibility = View.VISIBLE

        val statusText = if (inscription.isFound) "Found" else "Missing"
        binding.tvStatus.text = statusText
        val statusColor = if (inscription.isFound) R.color.found_green else R.color.missing_red
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, statusColor))

        binding.tvCondition.text = "Condition: ${inscription.condition}"
    }

    private fun updateLanguageButton() {
        binding.btnToggleLanguage.text = if (isKannada) getString(R.string.english_translation) else getString(R.string.kannada_translation)
    }

    private fun shareStory() {
        currentInscription?.let { inscription ->
            val shareText = buildString {
                appendLine(inscription.title)
                appendLine(inscription.titleKannada)
                appendLine()
                appendLine("Dynasty: ${inscription.dynasty} | Ruler: ${inscription.ruler}")
                appendLine("Date: ${inscription.date} | Location: ${inscription.location}")
                appendLine()
                appendLine(if (isKannada) inscription.translationKannada else inscription.translationEnglish)
                appendLine()
                appendLine("Shared from Namma-Shasane app")
            }

            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            }
            startActivity(android.content.Intent.createChooser(shareIntent, "Share Story"))
        }
    }
}
