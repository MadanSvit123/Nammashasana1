package com.nammashasane.ui.map

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nammashasane.adapter.InscriptionAdapter
import com.nammashasane.databinding.FragmentInscriptionListBinding
import com.nammashasane.model.Inscription
import com.nammashasane.ui.story.StoryActivity
import com.nammashasane.viewmodel.InscriptionViewModel

class InscriptionListFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentInscriptionListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InscriptionViewModel by activityViewModels()
    private lateinit var adapter: InscriptionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInscriptionListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = InscriptionAdapter { inscription ->
            val intent = Intent(requireContext(), StoryActivity::class.java)
            intent.putExtra("inscription_id", inscription.id)
            startActivity(intent)
            dismiss()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.nearbyInscriptions.observe(viewLifecycleOwner, Observer { inscriptions ->
            adapter.submitList(inscriptions)
            binding.tvCount.text = "${inscriptions.size} inscriptions found nearby"
        })

        binding.btnClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
