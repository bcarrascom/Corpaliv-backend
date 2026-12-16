package com.example.corpalivapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "programas_favoritos")
data class ProgramaFavorito(@PrimaryKey val programaId: Long)
