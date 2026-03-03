package com.example.amgeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amgeapp.ui.theme.AmgeAppTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AmgeAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AmgeApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AmgeApp(modifier: Modifier = Modifier) {
    var estoque by remember { mutableStateOf(listOf<ItemEstoque>()) }
    var proximoId by remember { mutableStateOf(1) }
    var nome by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }
    var busca by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }

    val itemsFiltrados = if (busca.isEmpty()) {
        estoque
    } else {
        estoque.filter { it.nome.lowercase().contains(busca.lowercase()) }
    }

    val valorTotal = estoque.sumOf { it.quantidade * it.precoUnitario }
    val formatador = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Gestão de Estoque",
            fontSize = 24.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = Color(0xFF1F376D)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Nome do Item", color = Color(0xFF1F376D), modifier = Modifier.padding(bottom = 4.dp))
                TextField(
                    value = nome,
                    onValueChange = { nome = it },
                    placeholder = { Text("Ex: Produto A") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Text("Quantidade", color = Color(0xFF1F376D), modifier = Modifier.padding(bottom = 4.dp))
                TextField(
                    value = quantidade,
                    onValueChange = { quantidade = it },
                    placeholder = { Text("Ex: 100") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Text("Preço Unitário (R$)", color = Color(0xFF1F376D), modifier = Modifier.padding(bottom = 4.dp))
                TextField(
                    value = preco,
                    onValueChange = { preco = it },
                    placeholder = { Text("Ex: 25.50") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Button(
                    onClick = {
                        if (nome.isBlank() || quantidade.isBlank() || preco.isBlank()) {
                            mensagem = "❌ Preencha todos os campos!"
                            return@Button
                        }

                        try {
                            val qtd = quantidade.toInt()
                            val prc = preco.toDouble()

                            if (qtd <= 0 || prc <= 0) {
                                mensagem = "❌ Valores devem ser maiores que zero!"
                                return@Button
                            }

                            val novoItem = ItemEstoque(
                                id = proximoId++,
                                nome = nome,
                                quantidade = qtd,
                                precoUnitario = prc
                            )

                            estoque = estoque + novoItem
                            nome = ""
                            quantidade = ""
                            preco = ""
                            busca = ""
                            mensagem = "✅ Item adicionado!"

                        } catch (e: NumberFormatException) {
                            mensagem = "❌ Erro nos valores digitados!"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F376D))
                ) {
                    Text("Adicionar Item", color = Color.White)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            TextField(
                value = busca,
                onValueChange = { busca = it },
                placeholder = { Text("Buscar item...") },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Button(
                onClick = { /* Busca automática */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F376D))
            ) {
                Text("Buscar", color = Color.White)
            }
        }

        if (mensagem.isNotEmpty()) {
            Text(
                text = mensagem,
                modifier = Modifier.padding(bottom = 12.dp),
                color = if (mensagem.contains("✅")) Color.Green else Color.Red
            )
        }

        Text(
            "Itens do Estoque",
            fontSize = 16.sp,
            color = Color(0xFF1F376D),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp)
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            if (itemsFiltrados.isEmpty()) {
                Text(
                    "Nenhum item adicionado",
                    modifier = Modifier.padding(12.dp),
                    color = Color(0xFF666666)
                )
            } else {
                Column(modifier = Modifier.padding(12.dp)) {
                    itemsFiltrados.forEachIndexed { index, item ->
                        Text("${index + 1}. ${item.nome}")
                        Text("   Qtd: ${item.quantidade}")
                        Text("   Preço: R$ ${String.format("%.2f", item.precoUnitario)}")
                        Text("   Total: R$ ${String.format("%.2f", item.calcularValorTotal())}")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F376D))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Valor Total do Estoque",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    formatador.format(valorTotal),
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}