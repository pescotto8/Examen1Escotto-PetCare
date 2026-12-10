package com.example.examen1escotto

import java.io.Serializable

data class CuidadoMascota(
    val id: Long = 0,
    val nombreMascota: String,
    val tipoCuidado: String,
    val notas: String = "",
    val fecha: String,
    val hora: String,
    val imagenRecurso: Int,
    val realizado: Boolean = false
) : Serializable