package com.example.corpalivapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramaFavoritoDao {
    @Query("SELECT programaId FROM programas_favoritos")
    fun observarIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(favorito: ProgramaFavorito)

    @Delete
    suspend fun eliminar(favorito: ProgramaFavorito)
}
