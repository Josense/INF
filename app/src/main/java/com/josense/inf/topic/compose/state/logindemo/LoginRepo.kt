package com.josense.inf.topic.compose.state.logindemo

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

interface ILoginRepo {
    suspend fun login(username: String, password: String): Result<User>
}

class LoginRepoImpl: ILoginRepo {

    override suspend fun login(username: String, password: String): Result<User> {
        delay(1000.milliseconds)
        return Result.success(User(userId = "111", username = username))
    }
}


data class User(
    val userId: String,
    val username: String,
)