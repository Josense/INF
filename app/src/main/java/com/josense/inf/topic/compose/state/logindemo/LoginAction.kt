package com.josense.inf.topic.compose.state.logindemo

sealed interface LoginAction {
    data object Login: LoginAction

    data class InfoUpdate(
        val name: String? = null,
        val password: String? = null,
    ): LoginAction

    data class CheckedAction(
        val check: Boolean
    ): LoginAction
}