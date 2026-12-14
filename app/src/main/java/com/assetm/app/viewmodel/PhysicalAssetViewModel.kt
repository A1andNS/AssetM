package com.assetm.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.assetm.app.AssetApplication
import com.assetm.app.data.PhysicalAsset
import com.assetm.app.data.PhysicalAssetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhysicalAssetViewModel(private val repository: PhysicalAssetRepository) : ViewModel() {

    val items: StateFlow<List<PhysicalAsset>> = repository.all
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getById(id: Int) = repository.getById(id)

    fun add(name: String, price: Double, purchaseTime: Long, note: String) {
        viewModelScope.launch {
            repository.insert(
                PhysicalAsset(name = name, price = price, purchaseTime = purchaseTime, note = note)
            )
        }
    }

    fun update(item: PhysicalAsset) {
        viewModelScope.launch { repository.update(item) }
    }

    fun delete(item: PhysicalAsset) {
        viewModelScope.launch { repository.delete(item) }
    }

    companion object {
        fun factory(app: AssetApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(PhysicalAssetViewModel::class.java)) {
                        return PhysicalAssetViewModel(app.physicalRepository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
                }
            }
    }
}
