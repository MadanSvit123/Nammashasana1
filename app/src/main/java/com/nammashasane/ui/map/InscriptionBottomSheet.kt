package com.nammashasane.ui.map

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nammashasane.databinding.BottomSheetInscriptionBinding
import com.nammashasane.model.Inscription
import com.nammashasane.ui.story.StoryActivity

class InscriptionBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetInscriptionBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_INSCRIPTION = "inscription"

        fun newInstance(inscription: Inscription): InscriptionBottomSheet {
            val fragment = InscriptionBottomSheet()
            val args = Bundle()
            args.putParcelable(ARG_INSCRIPTION, inscription)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetInscriptionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val inscription = arguments?.getParcelable<Inscription>(ARG_INSCRIPTION) ?: return

        binding.tvTitle.text = inscription.title
        binding.tvTitleKannada.text = inscription.titleKannada
        binding.tvDynasty.text = "Dynasty: ${inscription.dynasty}"
        binding.tvRuler.text = "Ruler: ${inscription.ruler}"
        binding.tvDate.text = "Date: ${inscription.date}"
        binding.tvLocation.text = inscription.location
        binding.tvType.text = "Type: ${inscription.type}"
        binding.tvCondition.text = "Condition: ${inscription.condition}"

        binding.btnViewStory.setOnClickListener {
            val intent = Intent(requireContext(), StoryActivity::class.java)
            intent.putExtra("inscription_id", inscription.id)
            startActivity(intent)
            dismiss()
        }

        binding.btnClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
