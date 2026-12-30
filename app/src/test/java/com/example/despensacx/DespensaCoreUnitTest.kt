package com.example.despensacx

import com.example.despensacx.model.Categoria
import com.example.despensacx.model.UnidadMedida
import com.example.despensacx.utils.FormatUtils
import com.example.despensacx.utils.ZipBackupHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DespensaCoreUnitTest {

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
    fun categoriaAndUnidadMedida_arePopulated() {
        assertTrue(Categoria.entries.isNotEmpty())
        assertTrue(UnidadMedida.entries.isNotEmpty())
        assertFalse(Categoria.GENERAL.nombre.isBlank())
        assertFalse(UnidadMedida.PZA.label.isBlank())
    }
}
