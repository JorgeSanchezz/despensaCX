package com.example.despensacx

import com.example.despensacx.data.ListaEntity
import com.example.despensacx.data.ListaResumen
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TiendaTotalEntity
import com.example.despensacx.model.Categoria
import com.example.despensacx.model.UnidadMedida
import com.example.despensacx.utils.FormatUtils
import com.example.despensacx.utils.TotalesCalculator
import com.example.despensacx.utils.ZipBackupHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DespensaCoreUnitTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun formatCurrency_formatsPositiveAndZeroAmounts() {
        val zero = FormatUtils.formatCurrency(0.0)
        val positive = FormatUtils.formatCurrency(1234.50)

        assertTrue("Zero should include currency symbol", zero.contains("$"))
        assertTrue("Positive amount should contain formatted digits", positive.contains("1,234.50"))
    }

    @Test
    fun zipBackupDefaultName_hasExpectedPrefixAndExtension() {
        val fileName = ZipBackupHelper.generarNombreDefectoRespaldo()

        assertTrue(fileName.startsWith("DespensaCX_FullBackup_"))
        assertTrue(fileName.endsWith(".zip"))
    }

    @Test
    fun resolveSafeZipFile_blocksPathTraversalAndAllowsNormalFiles() {
        val targetDir = tempFolder.newFolder("tickets")

        assertNotNull(ZipBackupHelper.resolveSafeZipFile(targetDir, "ticket_1_12345.jpg"))
        assertNull(ZipBackupHelper.resolveSafeZipFile(targetDir, "../evil.jpg"))
        assertNull(ZipBackupHelper.resolveSafeZipFile(targetDir, "..\\evil.jpg"))
        assertNull(ZipBackupHelper.resolveSafeZipFile(targetDir, "sub/ticket.jpg"))
        assertNull(ZipBackupHelper.resolveSafeZipFile(targetDir, ""))
    }

    @Test
    fun totalesCalculator_respectsManualListAndStoreOverrides() {
        val listaAuto = ListaEntity(id = 1L, nombre = "Auto", fechaCreacion = "2026-12-01", fechaModificacion = "2026-12-01", archivada = false, presupuestoMaximo = 0.0)
        val listaManualTienda = ListaEntity(id = 2L, nombre = "TiendaManual", fechaCreacion = "2026-12-01", fechaModificacion = "2026-12-01", archivada = false, presupuestoMaximo = 0.0)
        val listaManualGlobal = ListaEntity(id = 3L, nombre = "GlobalManual", fechaCreacion = "2026-12-01", fechaModificacion = "2026-12-01", archivada = false, presupuestoMaximo = 0.0, totalManual = 999.0)

        val productos = listOf(
            ProductoEntity(id = 1L, listaId = 1L, tiendaId = 10L, descripcion = "Leche", precio = 30.0, cantidad = 2.0, seleccionado = true),
            ProductoEntity(id = 2L, listaId = 2L, tiendaId = 10L, descripcion = "Arroz", precio = 40.0, cantidad = 1.0, seleccionado = true),
            ProductoEntity(id = 3L, listaId = 2L, tiendaId = 20L, descripcion = "Pan", precio = 50.0, cantidad = 1.0, seleccionado = true),
            ProductoEntity(id = 4L, listaId = 3L, tiendaId = 10L, descripcion = "Cafe", precio = 100.0, cantidad = 1.0, seleccionado = true)
        )
        val resumenes = mapOf(
            1L to ListaResumen(listaId = 1L, total = 60.0, totalSeleccionado = 60.0, totalProductos = 1),
            2L to ListaResumen(listaId = 2L, total = 90.0, totalSeleccionado = 90.0, totalProductos = 2),
            3L to ListaResumen(listaId = 3L, total = 100.0, totalSeleccionado = 100.0, totalProductos = 1)
        )
        val totalesManualesTienda = listOf(
            TiendaTotalEntity(listaId = 2L, tiendaId = 10L, totalManual = 120.0)
        )

        val totales = TotalesCalculator.calcularTotalesEfectivosListas(
            listas = listOf(listaAuto, listaManualTienda, listaManualGlobal),
            resumenesMap = resumenes,
            totalesTiendaList = totalesManualesTienda,
            productosList = productos
        )

        assertEquals(60.0, totales[1L] ?: 0.0, 0.001)
        assertEquals(170.0, totales[2L] ?: 0.0, 0.001) // 120 manual tienda 10 + 50 tienda 20
        assertEquals(999.0, totales[3L] ?: 0.0, 0.001) // 999 manual global
    }

    @Test
    fun totalesEstadistica_respectsManualStoreAndListTotals() {
        val listaConManualTienda = ListaEntity(id = 2L, nombre = "Semanal", fechaCreacion = "2026-12-01", fechaModificacion = "2026-12-01", archivada = false, presupuestoMaximo = 0.0)
        val productos = listOf(
            ProductoEntity(id = 1L, listaId = 2L, tiendaId = 10L, descripcion = "Arroz", precio = 40.0, cantidad = 1.0, seleccionado = true),
            ProductoEntity(id = 2L, listaId = 2L, tiendaId = 20L, descripcion = "Pan", precio = 50.0, cantidad = 1.0, seleccionado = true)
        )

        val (totalConTiendaManual, desglose) = TotalesCalculator.calcularTotalEfectivoEstadistica(
            lista = listaConManualTienda,
            productosSeleccionados = productos,
            totalesManualesPorTienda = mapOf(10L to 120.0)
        )
        assertEquals(170.0, totalConTiendaManual, 0.001)
        assertEquals(120.0, desglose[10L] ?: 0.0, 0.001)
        assertEquals(50.0, desglose[20L] ?: 0.0, 0.001)

        val listaConManualGlobal = listaConManualTienda.copy(totalManual = 500.0)
        val (totalGlobalManual, _) = TotalesCalculator.calcularTotalEfectivoEstadistica(
            lista = listaConManualGlobal,
            productosSeleccionados = productos,
            totalesManualesPorTienda = mapOf(10L to 120.0)
        )
        assertEquals(500.0, totalGlobalManual, 0.001)
    }

    @Test
    fun categoriaAndUnidadMedida_arePopulated() {
        assertTrue(Categoria.entries.isNotEmpty())
        assertTrue(UnidadMedida.entries.isNotEmpty())
        assertFalse(Categoria.GENERAL.nombre.isBlank())
        assertFalse(UnidadMedida.PZA.label.isBlank())
    }
}
