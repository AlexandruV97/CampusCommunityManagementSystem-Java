package util

import java.io.EOFException
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object ConsoleInput {
    private val console = System.console()
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT)

    fun optional(prompt: String): String {
        print(prompt)
        val line = if (console == null) readlnOrNull() else console.readLine()
        return line?.trim() ?: throw EOFException()
    }

    fun text(prompt: String, default: String? = null): String =
        readValue(prompt, default, "Enter a value.") { it.takeIf(String::isNotBlank) }

    fun password(prompt: String): String {
        print(prompt)
        if (console == null) return readlnOrNull() ?: throw EOFException()
        val characters = console.readPassword() ?: throw EOFException()
        return String(characters).also { characters.fill('\u0000') }
    }

    fun choice(): Int? = optional("Select option: ").toIntOrNull()

    fun positiveNumber(prompt: String, default: Int? = null): Int =
        readValue(prompt, default, "Enter a positive whole number.") {
            it.toIntOrNull()?.takeIf { number -> number > 0 }
        }

    fun date(prompt: String, default: LocalDate? = null): LocalDate =
        readValue(prompt, default, "Enter a valid date in YYYY-MM-DD format.", LocalDate::parse)

    fun time(prompt: String, default: LocalTime? = null): LocalTime =
        readValue(prompt, default, "Enter a valid time in HH:mm format.") {
            LocalTime.parse(it, timeFormat)
        }

    fun confirm(prompt: String): Boolean =
        readValue("$prompt (y/n): ", null, "Enter y or n.") {
            when (it.lowercase()) {
                "y" -> true
                "n" -> false
                else -> null
            }
        }

    fun runAction(action: () -> Unit) {
        try {
            action()
        } catch (error: IllegalArgumentException) {
            println(error.message)
        }
    }

    fun runSession(action: () -> Unit) {
        try {
            action()
        } catch (_: EOFException) {
            println("\nInput closed. Exiting.")
        }
    }

    private fun <T : Any> readValue(
        prompt: String,
        default: T?,
        error: String,
        parse: (String) -> T?
    ): T {
        while (true) {
            val input = optional(prompt)
            if (input.isEmpty() && default != null) return default
            val value = try {
                parse(input)
            } catch (_: DateTimeParseException) {
                null
            }
            if (value != null) return value
            println(error)
        }
    }
}
