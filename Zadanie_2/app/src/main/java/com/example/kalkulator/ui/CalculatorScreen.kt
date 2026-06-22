package com.example.kalkulator.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kalkulator.CalculatorViewModel

 // Główny widok kalkulatora
 // Sprawdza w jakiej pozycji jest telefon i decyduje, który układ wyświetlić

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val configuration = LocalConfiguration.current
    // Sprawdzam czy użytkownik trzyma telefon pionowo czy poziomo
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F172A)
    ) {
        if (isLandscape) {
            CalculatorLandscape(viewModel)
        } else {
            CalculatorPortrait(viewModel)
        }
    }
}

 // Układ pionowy, wszystko jedno pod drugim
@Composable
fun CalculatorPortrait(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // Dodajem przewijanie, żeby nic nie uciekło na mniejszych ekranach
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HeaderSection()

        Spacer(modifier = Modifier.height(32.dp))

        InputSection(viewModel)

        Spacer(modifier = Modifier.height(32.dp))

        OperationsSection(viewModel)

        Spacer(modifier = Modifier.height(32.dp))

        ResultSection(viewModel)
    }
}

// Układ poziomy, dzielimy ekran na dwie kolumny dla miejsca
@Composable
fun CalculatorLandscape(viewModel: CalculatorViewModel) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Lewa strona: Tytuł i pola tekstowe
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeaderSection()
            Spacer(modifier = Modifier.height(24.dp))
            InputSection(viewModel)
        }

        // Taki pionowy pasek oddzielający sekcje
        VerticalDivider(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            color = Color(0xFF334155)
        )

        // Prawa strona: Przyciski działań i wynik
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OperationsSection(viewModel)
            Spacer(modifier = Modifier.height(24.dp))
            ResultSection(viewModel)
        }
    }
}

 // nagłówek z nazwą aplikacji

@Composable
fun HeaderSection() {
    Text(
        text = "KALKULATOR",
        color = Color(0xFF38BDF8),
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 4.sp
    )
    Text(
        text = "zad 2",
        color = Color(0xFF64748B),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.sp
    )
}

 // Sekcja z polami do wpisywania liczb

@Composable
fun InputSection(viewModel: CalculatorViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NumberTextField(
            value = viewModel.firstNumber,
            onValueChange = { viewModel.onFirstNumberChanged(it) },
            label = "Liczba 1"
        )
        Spacer(modifier = Modifier.height(16.dp))
        NumberTextField(
            value = viewModel.secondNumber,
            onValueChange = { viewModel.onSecondNumberChanged(it) },
            label = "Liczba 2"
        )
    }
}

//Specjalne pole tekstowe, które pilnuje, żeby użytkownik nie wpisał tam bzdur

@Composable
fun NumberTextField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { 
            // pozwalamy tylko na cyfry i ewentualny minus na początku
            if (it.isEmpty() || it == "-" || it.matches(Regex("-?\\d*"))) {
                onValueChange(it)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), // Wywołujemy klawiaturę numeryczną
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF38BDF8),
            unfocusedBorderColor = Color(0xFF334155),
            focusedLabelColor = Color(0xFF38BDF8),
            unfocusedLabelColor = Color(0xFF94A3B8),
            cursorColor = Color(0xFF38BDF8)
        ),
        modifier = Modifier.fillMaxWidth(0.9f),
        shape = RoundedCornerShape(16.dp)
    )
}

 // Sekcja z przyciskami do działań matematycznych

@Composable
fun OperationsSection(viewModel: CalculatorViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OperationButton("+") { viewModel.calculate(CalculatorViewModel.Operation.ADD) }
            OperationButton("−") { viewModel.calculate(CalculatorViewModel.Operation.SUBTRACT) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OperationButton("×") { viewModel.calculate(CalculatorViewModel.Operation.MULTIPLY) }
            OperationButton("÷") { viewModel.calculate(CalculatorViewModel.Operation.DIVIDE) }
        }
    }
}

 // Tu wyświetlamy wynik albo błąd

@Composable
fun ResultSection(viewModel: CalculatorViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (viewModel.result.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WYNIK",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = viewModel.result,
                        color = Color(0xFF2DD4BF),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Wyświetlamy błąd tylko jeśli faktycznie jakiś mamy
        if (viewModel.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = viewModel.errorMessage!!,
                color = Color(0xFFFB7185), // Różowo-czerwony, żeby rzucał się w oczy
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

// Stylowy przycisk do operacji matematycznych

@Composable
fun OperationButton(symbol: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = Color(0xFF1E293B),
            contentColor = Color(0xFF38BDF8)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(72.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = symbol,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, name = "Portrait")
@Composable
fun CalculatorPortraitPreview() {
    MaterialTheme {
        CalculatorScreen(CalculatorViewModel())
    }
}

@Preview(showBackground = true, name = "Landscape", widthDp = 800, heightDp = 400)
@Composable
fun CalculatorLandscapePreview() {
    MaterialTheme {
        CalculatorScreen(CalculatorViewModel())
    }
}
