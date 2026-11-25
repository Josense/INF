package com.josense.inf.topic.compose.state.logindemo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel: ViewModel() {
    private val repo: ILoginRepo = LoginRepoImpl()

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _eventChannel = Channel<LoginEvent>()
    val eventChannel = _eventChannel.receiveAsFlow()


    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.CheckedAction -> {
                _state.update { it.copy(checked = action.check) }
            }
            is LoginAction.InfoUpdate -> {
                _state.update {
                    val newName = action.name ?: _state.value.username
                    val newPassword = action.password ?: _state.value.password
                    it.copy(username = newName, password = newPassword)
                }
            }
            is LoginAction.Login -> {
                login()
            }
        }
    }

    fun login() {
        val curr = _state.value
        if (curr.isRequesting) return
        if (curr.checked.not()) {
            viewModelScope.launch { _eventChannel.send(LoginEvent.ShowDialog) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isRequesting = true, result = "") }
            try {
                val result = repo.login(curr.username, curr.password)
                result.onSuccess { user ->
                    _state.update { it.copy(result = user.username) }
                    withContext(NonCancellable) {
                        saveUserData(user)
                    }
                }.onFailure {
                    _state.update { it.copy(result = "error") }
                }
            } finally {
                _state.update { it.copy(isRequesting = false) }
            }
        }
    }

    fun saveUserData(user: User) {
        //
    }
}
