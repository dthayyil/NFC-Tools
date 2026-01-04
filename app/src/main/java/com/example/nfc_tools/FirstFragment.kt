package com.example.nfc_tools

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nfc_tools.data.NfcTag
import com.example.nfc_tools.databinding.FragmentFirstBinding
import com.example.nfc_tools.hce.MyHostApduService
import androidx.navigation.fragment.findNavController
import com.example.nfc_tools.ui.NfcTagListAdapter
import com.example.nfc_tools.ui.NfcTagViewModel
import com.example.nfc_tools.ui.NfcTagViewModelFactory
import com.example.nfc_tools.util.TagIdValidator
import kotlinx.coroutines.launch

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    private val nfcTagViewModel: NfcTagViewModel by viewModels {
        NfcTagViewModelFactory((activity?.application as NfcToolsApplication).database.nfcTagDao())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = NfcTagListAdapter(
            onItemClicked = { tag ->
                // open details when item tapped
                val bundle = android.os.Bundle().apply { putString("tagId", tag.tagId) }
                findNavController().navigate(R.id.action_FirstFragment_to_TagDetailsFragment, bundle)
            },
            onDetailsClicked = { tag ->
                // icon tap opens details page as well
                val bundle = android.os.Bundle().apply { putString("tagId", tag.tagId) }
                findNavController().navigate(R.id.action_FirstFragment_to_TagDetailsFragment, bundle)
            }
        )
        binding.recyclerview.adapter = adapter
        binding.recyclerview.layoutManager = LinearLayoutManager(context)

        viewLifecycleOwner.lifecycleScope.launch {
            nfcTagViewModel.allTags.collect { tags ->
                tags.let { adapter.submitList(it) }
            }
        }

        binding.fabAddTag.setOnClickListener {
            showAddTagDialog()
        }
    }

    fun showSaveTagDialog(tagId: String) {
        if (!TagIdValidator.isValid(tagId)) {
            Toast.makeText(requireContext(), "Invalid tag ID", Toast.LENGTH_SHORT).show()
            return
        }
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Save NFC Tag")
        val input = EditText(requireContext())
        input.hint = "Enter Tag Name"
        builder.setView(input)

        builder.setPositiveButton("Save") { _, _ ->
            val tagName = input.text.toString()
            if (tagName.isNotBlank()) {
                val newTag = NfcTag(name = tagName, tagId = tagId)
                nfcTagViewModel.insert(newTag)
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }

    private fun showAddTagDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Add NFC Tag")

        val layout = layoutInflater.inflate(R.layout.dialog_add_tag, null)
        val nameInput = layout.findViewById<EditText>(R.id.tag_name_input)
        val idInput = layout.findViewById<EditText>(R.id.tag_id_input)

        builder.setView(layout)

        builder.setPositiveButton("Add") { _, _ ->
            val tagName = nameInput.text.toString()
            val tagId = idInput.text.toString()
            if (tagName.isNotBlank() && tagId.isNotBlank()) {
                if (!TagIdValidator.isValid(tagId)) {
                    Toast.makeText(requireContext(), "Invalid tag ID format", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newTag = NfcTag(name = tagName, tagId = tagId)
                nfcTagViewModel.insert(newTag)
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }

    private fun showEmulateTagDialog(tag: NfcTag) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Emulate Tag")
        builder.setMessage("Emulate tag: ${tag.name}?")

        builder.setPositiveButton("Emulate") { _, _ ->
            MyHostApduService.selectedTagId = tag.tagId
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}