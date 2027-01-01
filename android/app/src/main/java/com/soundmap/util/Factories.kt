package com.soundmap.util
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
class Factory<T:ViewModel>(private val build:()->T):ViewModelProvider.Factory { @Suppress("UNCHECKED_CAST") override fun <R:ViewModel> create(modelClass:Class<R>)=build() as R }
