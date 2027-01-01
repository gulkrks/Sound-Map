package com.soundmap.ui.auth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundmap.data.auth.TokenStore
import com.soundmap.data.repository.SoundRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.soundmap.util.userError
data class AuthUiState(val loggedIn:Boolean=false,val loading:Boolean=false,val error:String?=null)
class AuthViewModel(private val repo:SoundRepository,private val tokens:TokenStore):ViewModel(){ private val _state=MutableStateFlow(AuthUiState(tokens.token()!=null)); val state=_state.asStateFlow()
 fun login(email:String,password:String,registerName:String?=null)=viewModelScope.launch { if(email.isBlank()||password.isBlank()||(registerName!=null&&registerName.isBlank())){_state.value=AuthUiState(error="Gerekli alanları doldur.");return@launch};if(registerName!=null&&password.length<8){_state.value=AuthUiState(error="Parola en az 8 karakter olmalı.");return@launch};_state.value=AuthUiState(loading=true); runCatching { if(registerName==null)repo.login(email,password) else repo.register(registerName,email,password) }.onSuccess{tokens.save(it.token);_state.value=AuthUiState(true)}.onFailure{_state.value=AuthUiState(error=userError(it,if(registerName==null)"giriş" else "Hesap oluşturma"))} }
 fun clearError(){_state.value=_state.value.copy(error=null)}
 fun logout(){tokens.clear();_state.value=AuthUiState()}}
