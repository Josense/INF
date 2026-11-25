package com.josense.inf.topic.compose.state.logindemo

sealed interface LoginEvent {
    data object ShowDialog: LoginEvent
}