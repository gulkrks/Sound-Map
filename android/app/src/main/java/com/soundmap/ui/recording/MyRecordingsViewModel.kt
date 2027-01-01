package com.soundmap.ui.recording
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundmap.data.model.Recording
import com.soundmap.data.repository.SoundRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.soundmap.util.userError
class MyRecordingsViewModel(private val repo:SoundRepository):ViewModel(){private val _items=MutableStateFlow<List<Recording>>(emptyList());val items=_items.asStateFlow();private val _error=MutableStateFlow<String?>(null);val error=_error.asStateFlow();fun refresh()=viewModelScope.launch{_error.value=null;runCatching{repo.mine()}.onSuccess{_items.value=it}.onFailure{_error.value=userError(it,"Kayıtları yükleme")}};fun delete(id:String)=viewModelScope.launch{_error.value=null;runCatching{repo.delete(id)}.onSuccess{refresh()}.onFailure{_error.value=userError(it,"Kayıt silme")}}}
