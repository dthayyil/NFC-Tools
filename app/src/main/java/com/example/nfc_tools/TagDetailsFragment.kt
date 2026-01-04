package com.example.nfc_tools

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.nfc_tools.hce.MyHostApduService
import kotlinx.coroutines.launch

class TagDetailsFragment : Fragment() {

    private var tagId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tagId = arguments?.getString("tagId")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_tag_details, container, false)
        val tv = root.findViewById<TextView>(R.id.properties_text)
        val btnEmulate = root.findViewById<Button>(R.id.btn_emulate)

        if (tagId == null) {
            tv.text = "No tag id provided"
            btnEmulate.isEnabled = false
            return root
        }

        val dao = (requireActivity().application as NfcToolsApplication).database.nfcTagPropertiesDao()
        lifecycleScope.launch {
            val json = dao.getPropertiesJsonForTag(tagId!!)
            tv.text = json ?: "No properties stored for this tag"
        }

        btnEmulate.setOnClickListener {
            MyHostApduService.selectedTagId = tagId
            Toast.makeText(requireContext(), "Selected tag for emulation", Toast.LENGTH_SHORT).show()
        }

        return root
    }
}
