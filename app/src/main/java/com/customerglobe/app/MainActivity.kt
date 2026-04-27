package com.customerglobe.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.customerglobe.app.data.Customer
import com.customerglobe.app.data.CustomerRepository
import com.customerglobe.app.ui.CustomerDetailScreen
import com.customerglobe.app.ui.CustomerListContent
import com.customerglobe.app.ui.GlobeScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomerGlobeApp()
        }
    }
}

@Composable
fun CustomerGlobeApp() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7EC8FF),
            secondary = Color(0xFFE53935),
            background = Color(0xFF0B1020),
            surface = Color(0xFF111A33)
        )
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppNav()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppNav() {
    val nav = rememberNavController()
    val customers = remember { CustomerRepository.all() }

    NavHost(navController = nav, startDestination = "globe") {
        composable("globe") {
            GlobeWithSheet(
                customers = customers,
                onOpenCustomer = { id -> nav.navigate("customer/$id") }
            )
        }
        composable("customer/{id}") { backStack ->
            val id = backStack.arguments?.getString("id").orEmpty()
            val customer = remember(id) { CustomerRepository.byId(id) }
            if (customer == null) {
                nav.popBackStack()
            } else {
                CustomerDetailScreen(
                    customer = customer,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlobeWithSheet(
    customers: List<Customer>,
    onOpenCustomer: (String) -> Unit
) {
    var selectedCityId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCity by rememberSaveable { mutableStateOf("") }
    var selectedCountry by rememberSaveable { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    GlobeScreen(
        customers = customers,
        onCityClicked = { cityId, city, country ->
            selectedCityId = cityId
            selectedCity = city
            selectedCountry = country
        },
        onCountryClicked = { _, _ -> /* country zoom is handled in JS */ }
    )

    LaunchedEffect(selectedCityId) {
        if (selectedCityId != null) {
            sheetState.show()
        }
    }

    if (selectedCityId != null) {
        val cityCustomers = remember(selectedCityId) {
            CustomerRepository.byCityId(selectedCityId!!)
        }
        ModalBottomSheet(
            onDismissRequest = { selectedCityId = null },
            sheetState = sheetState
        ) {
            CustomerListContent(
                title = selectedCity,
                subtitle = "$selectedCountry · ${cityCustomers.size} müşteri",
                customers = cityCustomers,
                onCustomerClick = { customer ->
                    scope.launch {
                        sheetState.hide()
                        selectedCityId = null
                        onOpenCustomer(customer.id)
                    }
                }
            )
        }
    }
}
