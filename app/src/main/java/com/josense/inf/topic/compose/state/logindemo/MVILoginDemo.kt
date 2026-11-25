package com.josense.inf.topic.compose.state.logindemo

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.Flow

@Composable
fun MVILoginDemo(
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val eventFlow = viewModel.eventChannel

    LoginScreen(state, eventFlow, viewModel::onAction)
}


@Composable
fun LoginScreen(
    state: LoginState,
    eventFlow: Flow<LoginEvent>,
    action: (LoginAction) -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(eventFlow) {
        eventFlow.collect {
            if (it == LoginEvent.ShowDialog) {
                Toast.makeText(context, "请勾选隐私协议", Toast.LENGTH_SHORT).show()
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextField(
            value = state.username,
            onValueChange = { value ->
                action(LoginAction.InfoUpdate(name = value))
            },
            placeholder = {
                Text("用户名")
            }
        )

        TextField(
            value = state.password,
            onValueChange = { value ->
                action(LoginAction.InfoUpdate(password = value))
            },
            placeholder = {
                Text("密码")
            }
        )

        Row {
            Checkbox(
                checked = state.checked,
                onCheckedChange = { check ->
                    action(LoginAction.CheckedAction(check = check))
                }
            )
            Text(text = "隐私协议")
        }

        Button(
            onClick = {
                action(LoginAction.Login)
            },
            enabled = state.enableLogin
        ) {
            Text("Login")
        }
        if (state.result.isNotEmpty()) {
            Text(
                text = "result: ${state.result}"
            )
        }
    }
}