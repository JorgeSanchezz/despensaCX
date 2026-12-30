package com.example.despensacx.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TiendaDao {
    @Insert
    suspend fun insert(tienda: TiendaEntity): Long

    @Update
    suspend fun update(tienda: TiendaEntity)

    @Delete
    suspend fun delete(tienda: TiendaEntity)

    @Query("SELECT * FROM tiendas ORDER BY orden ASC, nombre ASC")
    fun getAllTiendas(): Flow<List<TiendaEntity>>

    @Query("SELECT * FROM tiendas ORDER BY orden ASC, nombre ASC")
    fun getAllTiendasSync(): List<TiendaEntity>

    @Query("SELECT COUNT(*) FROM tiendas")
    fun getCountSync(): Int

    @Query("SELECT COUNT(*) FROM productos WHERE tiendaId = :tiendaId")
    fun countProductosByTiendaSync(tiendaId: Long): Int

    @Query("DELETE FROM tiendas")
    suspend fun deleteAll()
}
