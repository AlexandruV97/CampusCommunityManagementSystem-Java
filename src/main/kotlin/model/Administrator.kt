package model

class Administrator(username: String, password: String) :
    User(username, password, UserRole.ADMINISTRATOR)
