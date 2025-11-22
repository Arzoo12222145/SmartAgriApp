package com.example.smartagri2

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class CropViewModel(private val cropDao: CropDao) : ViewModel() {

    private val _allCrops = MutableLiveData<List<Crop>>()
    val allCrops: LiveData<List<Crop>> = _allCrops

    init {
        viewModelScope.launch {
            cropDao.getAllCrops().collect { crops ->
                _allCrops.postValue(crops)
            }
        }
    }

    fun insert(crop: Crop) = viewModelScope.launch {
        cropDao.insert(crop)
    }
}

class CropViewModelFactory(private val cropDao: CropDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CropViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CropViewModel(cropDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}