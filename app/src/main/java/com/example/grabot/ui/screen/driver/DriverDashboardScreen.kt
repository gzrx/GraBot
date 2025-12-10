package com.example.grabot.ui.screen.driver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.grabot.ui.composables.NumberInput
import com.example.grabot.ui.composables.SingleChoiceSegmentedButtons
import com.example.grabot.ui.screen.auth.AuthViewModel
import com.example.grabot.ui.screen.passenger.TopDashboardBar

val PRICE_CONSTRAINTS_RM = 1..100
val DISTANCE_CONSTRAINTS_KM = 0..100

@Composable
fun DriverDashboardScreen(
    navController: NavHostController,
    modifier: Modifier,
    authViewModel: AuthViewModel,
    driverViewModel: DriverViewModel
) {

    LaunchedEffect(Unit) {
        // Fetch listings
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {

        TopDashboardBar(onLogout = { authViewModel.logout() })


        var priceRange by remember { mutableStateOf(1..5) }
        var distanceRange by remember { mutableStateOf(0..5) }
        var passengers by remember { mutableIntStateOf(0) }



        Column( // search filters section
            modifier = Modifier.padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(    // price range filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                NumberInput(
                    initialValue = priceRange.first,
                    intRange = PRICE_CONSTRAINTS_RM,
                    visualTransformation = PrefixTransformation("RM "),
                    onValueChange = { }
                )
                Text(
                    text = "—",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                NumberInput(
                    initialValue = priceRange.last,
                    intRange = PRICE_CONSTRAINTS_RM,
                    visualTransformation = PrefixTransformation("RM "),
                    onValueChange = { }
                )
            }
            HorizontalDivider()
            Row(    // distance range filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                NumberInput(
                    initialValue = distanceRange.first,
                    intRange = DISTANCE_CONSTRAINTS_KM,
                    visualTransformation = SuffixTransformation(" KM"),
                    onValueChange = { }
                )
                Text(
                    text = "—",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                NumberInput(
                    initialValue = distanceRange.last,
                    intRange = DISTANCE_CONSTRAINTS_KM,
                    visualTransformation = SuffixTransformation(" KM"),
                    onValueChange = { }
                )
            }
            HorizontalDivider()
            Row(    // number of passengers filter row
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(8.dp)
            ) {
                Text(
                    text = "Passengers",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.weight(.5f))
                SingleChoiceSegmentedButtons(
                    options = listOf("1", "2", "3", "4"),
                    selectedIndex = passengers,
                    onOptionSelected = {
                        passengers = it
                    }
                )
            }
            HorizontalDivider()
        }

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "Rides listings here",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent // card fully transparent
            ),
            elevation = CardDefaults.cardElevation(0.dp) // remove shadow
        )
        {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {



                Spacer(modifier = Modifier.height(8.dp))



            }
        }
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
