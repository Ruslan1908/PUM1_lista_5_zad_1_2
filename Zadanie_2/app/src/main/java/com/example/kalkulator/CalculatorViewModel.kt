package com.example.kalkulator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Tu siedzi cała "mózgownica" naszego kalkulatora.
 * ViewModel dba o to, żeby dane nie zniknęły przy obracaniu ekranu.
 */
class CalculatorViewModel : ViewModel() {

    // Tutaj trzymamy stan - dzięki mutableStateOf, Compose wie, że ma przerysować ekran, jak coś się zmieni.
    var firstNumber by mutableStateOf("")
        private set
    var secondNumber by mutableStateOf("")
        private set
    var result by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Proste funkcje do aktualizacji liczb wpisywanych przez użytkownika
    fun onFirstNumberChanged(value: String) {
        firstNumber = value
    }

    fun onSecondNumberChanged(value: String) {
        secondNumber = value
    }

    /**
     * Główna funkcja licząca. Sprawdza czy dane są poprawne i wykonuje wybraną operację.
     */
    fun calculate(operation: Operation) {
        errorMessage = null // Na start czyścimy stare błędy
        
        // Próbujemy zamienić tekst na liczby. Używamy Long, żeby obsłużyć większe wartości całkowite.
        val a = firstNumber.toLongOrNull()
        val b = secondNumber.toLongOrNull()

        // Jeśli coś jest nie tak z liczbami (puste albo za duże), dajemy znać użytkownikowi
        if (a == null || b == null) {
            if (firstNumber.isEmpty() || secondNumber.isEmpty()) {
                errorMessage = "Wprowadź obie liczby"
            } else {
                errorMessage = "Liczba jest zbyt duża"
            }
            result = ""
            return
        }

        try {
            val res = when (operation) {
                Operation.ADD -> (a + b).toDouble()
                Operation.SUBTRACT -> (a - b).toDouble()
                Operation.MULTIPLY -> (a * b).toDouble()
                Operation.DIVIDE -> {
                    // Klasyk - sprawdzamy czy ktoś nie próbuje dzielić przez zero
                    if (b == 0L) {
                        errorMessage = "Nie można dzielić przez zero!"
                        null
                    } else {
                        a.toDouble() / b.toDouble()
                    }
                }
            }

            // Formatuje wynik - jeśli to liczba całkowita (np. 5.0), to ucinamy to ".0"
            result = if (res == null) {
                ""
            } else {
                val s = res.toString()
                if (s.endsWith(".0")) s.dropLast(2) else s
            }
        } catch (e: Exception) {
            // Tak na wszelki wypadek, gdyby coś poszło nie tak
            errorMessage = "Błąd obliczeń"
            result = ""
        }
    }

    // Wyliczamy jakie działania możemy robić
    enum class Operation {
        ADD, SUBTRACT, MULTIPLY, DIVIDE
    }
}
