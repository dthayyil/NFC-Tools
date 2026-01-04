package com.example.nfc_tools.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nfc_tools.data.NfcTag
import com.example.nfc_tools.databinding.RecyclerviewItemBinding

class NfcTagListAdapter(
    private val onItemClicked: (NfcTag) -> Unit,
    private val onDetailsClicked: (NfcTag) -> Unit
) : ListAdapter<NfcTag, NfcTagListAdapter.NfcTagViewHolder>(NfcTagComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NfcTagViewHolder {
        val binding = RecyclerviewItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NfcTagViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NfcTagViewHolder, position: Int) {
        val current = getItem(position)
        holder.itemView.setOnClickListener { onItemClicked(current) }
        holder.binding.btnDetails.setOnClickListener { onDetailsClicked(current) }
        holder.bind(current)
    }

    class NfcTagViewHolder(val binding: RecyclerviewItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tag: NfcTag) {
            binding.tagName.text = tag.name
            binding.tagId.text = tag.tagId
        }
    }

    class NfcTagComparator : DiffUtil.ItemCallback<NfcTag>() {
        override fun areItemsTheSame(oldItem: NfcTag, newItem: NfcTag): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: NfcTag, newItem: NfcTag): Boolean = oldItem == newItem
    }
}