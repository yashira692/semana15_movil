package com.example.movil_semana15.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.example.movil_semana15.data.ProductRepository
import com.example.movil_semana15.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {

    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val email = user?.email ?: "Usuario"
    val userId = user?.uid ?: ""

    // Lista de productos en memoria
    val products = remember { mutableStateListOf<Product>() }

    // Mostrar/ocultar formulario
    var showForm by remember { mutableStateOf(false) }

    // Producto que se está editando (null = creando)
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    // Campos del formulario
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    fun clearForm() {
        editingProduct = null
        codigo = ""
        nombre = ""
        descripcion = ""
        precio = ""
        cantidad = ""
        estado = ""
        categoria = ""
    }

    // Escuchar cambios de Firestore
    DisposableEffect(userId) {
        if (userId.isBlank()) {
            onDispose { }
        } else {
            val registration: ListenerRegistration =
                ProductRepository.listenProducts(userId) { list ->
                    products.clear()
                    products.addAll(list)
                }

            onDispose {
                registration.remove()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Bienvenido/a 👋",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            auth.signOut()
                            onLogout()
                        }
                    ) {
                        Text("Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    clearForm()
                    showForm = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(Modifier.height(16.dp))

            // --------- TÍTULO LISTA ---------
            Text(
                text = "Mis productos",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

            // --------- LISTA DE PRODUCTOS ---------
            products.forEach { product ->
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text("Código: ${product.codigo}")
                        Text("Nombre: ${product.nombre}")
                        Text("Descripción: ${product.descripcion}")
                        Text("Precio: ${product.precio}")
                        Text("Cantidad: ${product.cantidad}")
                        Text("Estado: ${product.estado}")
                        Text("Categoría: ${product.categoria}")

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    // cargar datos para editar
                                    editingProduct = product
                                    codigo = product.codigo
                                    nombre = product.nombre
                                    descripcion = product.descripcion
                                    precio = product.precio.toString()
                                    cantidad = product.cantidad.toString()
                                    estado = product.estado
                                    categoria = product.categoria
                                    showForm = true
                                }
                            ) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    if (userId.isNotBlank() && product.id.isNotBlank()) {
                                        ProductRepository.deleteProduct(userId, product.id) { }
                                    }
                                }
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // --------- FORMULARIO NUEVO / EDITAR PRODUCTO ---------
            if (showForm) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (editingProduct == null) "Nuevo producto" else "Editar producto",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = codigo,
                            onValueChange = { codigo = it },
                            label = { Text("Código") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripción") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = precio,
                            onValueChange = { precio = it },
                            label = { Text("Precio") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = cantidad,
                            onValueChange = { cantidad = it },
                            label = { Text("Cantidad") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = estado,
                            onValueChange = { estado = it },
                            label = { Text("Estado") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(6.dp))

                        OutlinedTextField(
                            value = categoria,
                            onValueChange = { categoria = it },
                            label = { Text("Categoría") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = {
                                    if (userId.isBlank()) return@Button

                                    val product = Product(
                                        id = editingProduct?.id ?: "",
                                        codigo = codigo,
                                        nombre = nombre,
                                        descripcion = descripcion,
                                        precio = precio.toDoubleOrNull() ?: 0.0,
                                        cantidad = cantidad.toIntOrNull() ?: 0,
                                        estado = estado,
                                        categoria = categoria
                                    )

                                    if (editingProduct == null) {
                                        ProductRepository.addProduct(userId, product) { }
                                    } else {
                                        ProductRepository.updateProduct(userId, product) { }
                                    }

                                    clearForm()
                                    showForm = false
                                }
                            ) {
                                Text("Guardar")
                            }

                            OutlinedButton(
                                onClick = {
                                    clearForm()
                                    showForm = false
                                }
                            ) {
                                Text("Cancelar")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
