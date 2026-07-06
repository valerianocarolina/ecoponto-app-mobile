package com.ecoponto.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecoponto.mobile.ui.theme.EcoMutedText
import com.ecoponto.mobile.ui.theme.EcoText

@Composable
fun HomeScreen(
    onClienteLoginClick: () -> Unit,
    onEmpresaLoginClick: () -> Unit
) {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    EcoAppIcon()
                    Text(
                        text = "EcoPonto",
                        modifier = Modifier.padding(top = 18.dp),
                        color = EcoText,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Encontre pontos de coleta ou gerencie seus pontos",
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .widthIn(max = 320.dp),
                        color = EcoMutedText,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center
                    )
                }

                EcoActionCard(
                    title = "Sou Cliente",
                    description = "Encontre pontos de coleta proximos a voce",
                    icon = Icons.Filled.Person,
                    onClick = onClienteLoginClick
                )
                EcoActionCard(
                    title = "Sou Empresa",
                    description = "Gerencie seus pontos de reciclagem",
                    icon = Icons.Filled.Business,
                    onClick = onEmpresaLoginClick
                )

                Text(
                    text = "Escolha como deseja usar o aplicativo para continuar.",
                    modifier = Modifier.padding(top = 4.dp),
                    color = EcoMutedText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
