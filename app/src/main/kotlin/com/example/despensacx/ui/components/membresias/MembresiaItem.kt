package com.example.despensacx.ui.components.membresias

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.despensacx.data.MembresiaEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.ui.theme.DespensaCXTheme

@Composable
fun MembresiaItem(
    membresia: MembresiaEntity,
    tienda: TiendaEntity?,
    onClick: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Miniatura de la membresía
            AsyncImage(
                model = membresia.fotoPath,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentScale = ContentScale.Crop
            )
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tienda?.nombre ?: "Tienda desconocida",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (tienda != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(
                                    try {
                                        Color(android.graphics.Color.parseColor(tienda.color))
                                    } catch (e: Exception) {
                                        Color.Gray
                                    }
                                )
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Membresía Activa", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Preview(name = "MembresiaItem Light", showBackground = true)
@Preview(name = "MembresiaItem Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MembresiaItemPreview() {
    DespensaCXTheme(dynamicColor = false) {
        MembresiaItem(
            membresia = MembresiaEntity(id = 1L, tiendaId = 1L, fotoPath = ""),
            tienda = TiendaEntity(
                id = 1L,
                nombre = "Costco Wholesale",
                color = "#F44336",
                fechaRegistro = "2026-12-01",
                orden = 0
            ),
            onClick = {},
            onEliminar = {}
        )
    }
}
