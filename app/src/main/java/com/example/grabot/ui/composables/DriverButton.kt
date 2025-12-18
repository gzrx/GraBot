package com.example.grabot.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class DriverButtonState(
    val color: Color,
    val text: String? = null
) {
    Loading(
        color = Color(0xff888888)
    ),
    Arrive(
        color = Color(0xff3da44e),
        text = "Arrived on Pick Up Point"
    ),
    PickUp(
        color = Color(0xff005dc8),
        text = "Pick Up Passenger"
    ),
    DropOff(
        color = Color(0xFF770FDE),
        text = "Drop Off Passenger"
    )
}

@Composable
fun DriverButton(state: DriverButtonState, onClick: () -> Unit = {}) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(3.dp, state.color),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent
        )
    ) {
        if (state.text != null) {
            Text(text = state.text, color = state.color)
        } else {
            CircularProgressIndicator(
                color = state.color,
                modifier = Modifier
                    .height(30.dp)
                    .width(30.dp)
            )
        }
    }
}
