package com.example.nfc_tools.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nfc_tools.data.NfcTag
import com.example.nfc_tools.data.NfcTagDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class NfcTagViewModel(private val nfcTagDao: NfcTagDao) : ViewModel() {

    val allTags: Flow<List<NfcTag>> = nfcTagDao.getAllTags()

    fun insert(nfcTag: NfcTag) = viewModelScope.launch {
        nfcTagDao.insert(nfcTag)
    }
}

class NfcTagViewModelFactory(private val nfcTagDao: NfcTagDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NfcTagViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NfcTagViewModel(nfcTagDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}