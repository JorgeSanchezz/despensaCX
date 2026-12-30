package com.example.despensacx.ui.components.detalle

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.despensacx.data.TicketFotoEntity
import com.example.despensacx.ui.theme.DespensaCXTheme
import com.example.despensacx.utils.FormatUtils

@Composable
fun HeaderTienda(
    nombre: String, 
    color: String, 
    subtotal: Double,
    totalManual: Double? = null,
    fotoTicket: TicketFotoEntity? = null,
    compactMode: Boolean = false,
    isCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onVerFoto: (TicketFotoEntity) -> Unit = {},
    onEditTotalManual: () -> Unit = {}
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleCollapse() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = if (compactMode) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isCollapsed) Icons.Default.ChevronRight else Icons.Default.ExpandMore,
                contentDescription = if (isCollapsed) "Expandir" else "Colapsar",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(if (compactMode) 8.dp else 12.dp)
                    .clip(CircleShape)
                    .background(
                        try {
                            Color(android.graphics.Color.parseColor(color))
                        } catch (e: Exception) {
                            Color.Gray
                        }
                    )
            )
            Spacer(Modifier.width(if (compactMode) 8.dp else 12.dp))
            Text(
                text = nombre.uppercase(), 
                fontWeight = FontWeight.ExtraBold, 
                modifier = Modifier.weight(1f), 
                style = if (compactMode) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp
            )
            
            if (fotoTicket != null && !compactMode) {
                IconButton(onClick = { onVerFoto(fotoTicket) }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = "Ver ticket real",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
            }

            if (!compactMode) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEditTotalManual() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    if (totalManual != null) {
                        Text(
                            text = "✏️ " + FormatUtils.formatCurrency(totalManual),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = FormatUtils.formatCurrency(subtotal),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar total manual",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "HeaderTienda Light", showBackground = true)
@Preview(name = "HeaderTienda Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HeaderTiendaPreview() {
    DespensaCXTheme(dynamicColor = false) {
        HeaderTienda(
            nombre = "Costco",
            color = "#2196F3",
            subtotal = 1280.40,
            totalManual = null,
            isCollapsed = false
        )
    }
}
