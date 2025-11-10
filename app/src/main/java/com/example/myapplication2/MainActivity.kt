package com.example.myapplication2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication2.ui.theme.MyApplication2Theme
import kotlin.math.sqrt

// Enum để định nghĩa các loại số, giúp quản lý trạng thái dễ dàng hơn
enum class NumberType(val displayName: String) {
    ODD("Số lẻ"),
    EVEN("Số chẵn"),
    PRIME("Số nguyên tố"),
    PERFECT("Số hoàn hảo"),
    SQUARE("Số chính phương"),
    FIBONACCI("Số Fibonacci")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplication2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NumberScreen()
                }
            }
        }
    }
}

@Composable
fun NumberScreen() {
    // Trạng thái cho giá trị nhập vào
    var textInput by remember { mutableStateOf("100") }
    // Trạng thái cho loại số được chọn, mặc định là "Số lẻ"
    var selectedNumberType by remember { mutableStateOf(NumberType.ODD) }

    // Chuyển đổi textInput thành số nguyên, nếu không hợp lệ thì coi là 0
    val limit = textInput.toIntOrNull() ?: 0

    // Tính toán danh sách các số mỗi khi limit hoặc loại số thay đổi
    val numbers = remember(limit, selectedNumberType) {
        generateNumbers(limit, selectedNumberType)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // TextField cho người dùng nhập số
        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Nhập một số nguyên") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Nhóm các RadioButton để chọn loại số
        NumberTypeSelector(
            selectedType = selectedNumberType,
            onTypeSelected = { selectedNumberType = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Hiển thị danh sách số hoặc thông báo
        if (numbers.isEmpty()) {
            Text(
                text = "Không có số nào thỏa mãn",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(numbers) { number ->
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
fun NumberTypeSelector(selectedType: NumberType, onTypeSelected: (NumberType) -> Unit) {
    val numberTypes = NumberType.values()
    // Chia danh sách các loại số thành 2 hàng
    val rows = numberTypes.toList().chunked(3)

    Column {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEach { type ->
                    Row(
                        modifier = Modifier
                            .selectable(
                                selected = (type == selectedType),
                                onClick = { onTypeSelected(type) }
                            )
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (type == selectedType),
                            onClick = { onTypeSelected(type) }
                        )
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// Hàm trung tâm để tạo danh sách số dựa trên loại được chọn
fun generateNumbers(limit: Int, type: NumberType): List<Int> {
    return (1 until limit).filter { number ->
        when (type) {
            NumberType.ODD -> isOdd(number)
            NumberType.EVEN -> isEven(number)
            NumberType.PRIME -> isPrime(number)
            NumberType.PERFECT -> isPerfect(number)
            NumberType.SQUARE -> isSquare(number)
            NumberType.FIBONACCI -> isFibonacci(number)
        }
    }
}

// Các hàm kiểm tra từng loại số
fun isOdd(n: Int): Boolean = n % 2 != 0
fun isEven(n: Int): Boolean = n % 2 == 0

fun isPrime(n: Int): Boolean {
    if (n <= 1) return false
    for (i in 2..sqrt(n.toDouble()).toInt()) {
        if (n % i == 0) return false
    }
    return true
}

fun isPerfect(n: Int): Boolean {
    if (n <= 1) return false
    return (1 until n).filter { n % it == 0 }.sum() == n
}

fun isSquare(n: Int): Boolean {
    if (n < 1) return false
    val sqrt = sqrt(n.toDouble()).toInt()
    return sqrt * sqrt == n
}

// Một số là số Fibonacci nếu (5*n^2 + 4) hoặc (5*n^2 - 4) là số chính phương
fun isFibonacci(n: Int): Boolean {
    if (n < 0) return false
    return isSquare(5 * n * n + 4) || isSquare(5 * n * n - 4)
}
