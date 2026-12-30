package com.example.despensacx.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ListaDao {
    @Insert
    suspend fun insert(lista: ListaEntity): Long

    @Update
    suspend fun update(lista: ListaEntity)

    @Delete
    suspend fun delete(lista: ListaEntity)

    @Query("SELECT * FROM listas WHERE id = :id LIMIT 1")
    fun getByIdSync(id: Long): ListaEntity?

    @Query("SELECT * FROM listas WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<ListaEntity?>

    @Query("SELECT * FROM listas WHERE archivada = 1 ORDER BY id DESC")
    fun getListasArchivadas(): Flow<List<ListaEntity>>

    @Query("SELECT * FROM listas")
    fun getAllSync(): List<ListaEntity>

    @Query("SELECT * FROM listas WHERE archivada = 0")
    fun getListasActivasSync(): List<ListaEntity>

    @Query("SELECT * FROM listas WHERE archivada = 0")
    fun getListasActivas(): Flow<List<ListaEntity>>

    @Query("DELETE FROM listas")
    suspend fun deleteAll()
}
