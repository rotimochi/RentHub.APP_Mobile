package com.example.renthub.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.renthub.ui.theme.PrimaryBlue
import com.example.renthub.viewmodel.RentHubViewModel
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    navController: NavController,
    viewModel: RentHubViewModel,
    productId: Int
) {
    val isEditMode = productId != -1
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("game") }
    var showError by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }
    val isLoading by remember { viewModel.isLoading }
    val scope = rememberCoroutineScope()

    // Load product data if edit mode
    LaunchedEffect(productId) {
        if (isEditMode) {
            viewModel.getProductById(productId) { product ->
                if (product != null) {
                    name = product.name
                    description = product.description
                    price = product.price.toString()
                    selectedType = product.type
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Produk" else "Tambah Produk",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(
                        Icons.Default.Apps,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = PrimaryBlue
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Produk") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Harga (Rp/minggu)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tipe Produk",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilterChip(
                            selected = selectedType == "game",
                            onClick = { selectedType = "game" },
                            label = { Text("Game") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue.copy(alpha = 0.2f)
                            )
                        )
                        FilterChip(
                            selected = selectedType == "android",
                            onClick = { selectedType = "android" },
                            label = { Text("Android App") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue.copy(alpha = 0.2f)
                            )
                        )
                    }

                    if (showError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    if (showSuccess) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorText,
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            when {
                                name.isBlank() -> {
                                    showError = true
                                    errorText = "Nama produk harus diisi"
                                    showSuccess = false
                                }
                                description.isBlank() -> {
                                    showError = true
                                    errorText = "Deskripsi harus diisi"
                                    showSuccess = false
                                }
                                price.isBlank() -> {
                                    showError = true
                                    errorText = "Harga harus diisi"
                                    showSuccess = false
                                }
                                price.toIntOrNull() == null -> {
                                    showError = true
                                    errorText = "Harga harus berupa angka"
                                    showSuccess = false
                                }
                                else -> {
                                    if (isEditMode) {
                                        viewModel.updateProduct(
                                            id = productId,
                                            name = name,
                                            description = description,
                                            price = price.toInt(),
                                            type = selectedType
                                        ) { success, message ->
                                            if (success) {
                                                showSuccess = true
                                                showError = false
                                                errorText = message
                                                scope.launch {
                                                    delay(1500.milliseconds)
                                                    navController.popBackStack()
                                                }
                                            } else {
                                                showError = true
                                                showSuccess = false
                                                errorText = message
                                            }
                                        }
                                    } else {
                                        viewModel.addProduct(
                                            name = name,
                                            description = description,
                                            price = price.toInt(),
                                            type = selectedType
                                        ) { success, message ->
                                            if (success) {
                                                showSuccess = true
                                                showError = false
                                                errorText = message
                                                name = ""
                                                description = ""
                                                price = ""
                                                scope.launch {
                                                    delay(1500.milliseconds)
                                                    navController.popBackStack()
                                                }
                                            } else {
                                                showError = true
                                                showSuccess = false
                                                errorText = message
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text(if (isEditMode) "Update" else "Simpan", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
