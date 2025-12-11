package com.example.grabot.ui.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NumberInput(
    initialValue: Int,
    intRange: IntRange,
    visualTransformation: VisualTransformation,
    onValueChange: (Int) -> Unit,
) {
    var number by remember { mutableStateOf(initialValue.coerceIn(intRange)) }
    var textValue by remember { mutableStateOf(number.toString()) }
    Column (
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(4.dp)
            .width(100.dp)
            .height(30.dp)
        ,
    ){
        BasicTextField(
            value = textValue,
            onValueChange = { newValue ->
                val cleanValue = newValue.filter { it.isDigit() }

                textValue = cleanValue

                val newNumber = cleanValue.toIntOrNull()

                when {
                    newNumber == null && cleanValue.isEmpty() -> {
                        number = intRange.first
                        textValue = intRange.first.toString()
                        onValueChange(intRange.first)
                    }
                    newNumber != null -> {
                        if (newNumber in intRange) {
                            number = newNumber
                            onValueChange(newNumber)
                        } else if (newNumber > intRange.last) {
                            number = intRange.last
                            textValue = intRange.last.toString()
                            onValueChange(intRange.last)
                        } else if (newNumber < intRange.first) {
                            number = intRange.first
                            textValue = intRange.first.toString()
                            onValueChange(intRange.first)
                        }
                    }
                }
            },
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(fontSize = 16.sp, textAlign = TextAlign.Center),
        )
    }
}

class PrefixTransformation(private val prefix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val out = prefix + text.text

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offset + prefix.length
            override fun transformedToOriginal(offset: Int): Int {
                if (offset < prefix.length) return 0
                return offset - prefix.length
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

class SuffixTransformation(private val suffix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val result = text + AnnotatedString(suffix)
        val textLength = text.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return offset
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset > textLength) return textLength
                return offset
            }
        }

        return TransformedText(result, offsetMapping)
    }
}