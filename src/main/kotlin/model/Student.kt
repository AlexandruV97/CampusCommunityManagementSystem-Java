package model

class Student(
    val studentId: String,
    val fullName: String,
    val course: String,
    val email: String,
    username: String,
    password: String
) : User(username, password, UserRole.STUDENT)
