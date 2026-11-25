package com.josense.inf.topic.compose.state.logindemo

data class LoginState(
    val username: String = "",
    val password: String = "",
    val checked: Boolean = false,
    val isRequesting: Boolean = false,
    val result: String = ""
) {
    val enableLogin: Boolean
        get() = isPasswordValid() && isUserNameValid() && isRequesting.not()

    fun isUserNameValid(): Boolean = username.length >= 3
    fun isPasswordValid(): Boolean = password.length >= 3
}
