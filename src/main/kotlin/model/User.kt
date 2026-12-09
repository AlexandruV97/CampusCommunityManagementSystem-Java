package model

sealed class User(
    val username: String,
    private val password: String,
    val role: UserRole
) {
    fun verifyPassword(candidate: String): Boolean = password == candidate
}
