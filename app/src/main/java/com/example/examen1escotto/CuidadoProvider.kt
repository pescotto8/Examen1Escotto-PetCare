package com.example.examen1escotto

import java.util.Calendar

object CuidadoProvider {

    val cuidados: MutableList<CuidadoMascota> = mutableListOf()
    private var siguienteId = 1L

    // Añade el cuidado a la lista asignándole un id único
    fun insertar(cuidado: CuidadoMascota): CuidadoMascota {
        val nuevo = cuidado.copy(id = siguienteId++)
        cuidados.add(nuevo)
        return nuevo
    }

    // Sustituye el cuidado que tenga el mismo id
    fun actualizar(cuidado: CuidadoMascota) {
        val posicion = cuidados.indexOfFirst { it.id == cuidado.id }
        if (posicion != -1) {
            cuidados[posicion] = cuidado
        }
    }

    // 1º pendientes, 2º realizados y, dentro de cada grupo, del más reciente al más antiguo.
    // sortBy es estable: al ordenar por estado se mantiene el orden por fecha y hora.
    fun ordenar() {
        cuidados.sortByDescending { momento(it) }
        cuidados.sortBy { it.realizado }
    }

    // Convierte "dd/MM/yyyy" + "HH:mm" en "yyyyMMddHH:mm" para poder comparar como texto
    private fun momento(cuidado: CuidadoMascota): String {
        val partes = cuidado.fecha.split("/")
        return "${partes[2]}${partes[1]}${partes[0]}${cuidado.hora}"
    }

    // Fecha de hoy desplazada "dias" días, con formato dd/MM/yyyy
    fun fechaRelativa(dias: Int): String {
        val calendario = Calendar.getInstance()
        calendario.add(Calendar.DAY_OF_MONTH, dias)
        return String.format(
            "%02d/%02d/%04d",
            calendario.get(Calendar.DAY_OF_MONTH),
            calendario.get(Calendar.MONTH) + 1,
            calendario.get(Calendar.YEAR)
        )
    }

    fun inicializarDatosEjemplo() {
        if (cuidados.isNotEmpty()) return

        insertar(CuidadoMascota(
            nombreMascota = "Luna",
            tipoCuidado = "Paseo",
            notas = "Paseo por el parque y llevar su pelota favorita.",
            fecha = fechaRelativa(0),
            hora = "09:30",
            imagenRecurso = R.drawable.ilustracion_perro
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Milo",
            tipoCuidado = "Alimentación",
            notas = "Ración de comida húmeda y agua fresca.",
            fecha = fechaRelativa(0),
            hora = "13:00",
            imagenRecurso = R.drawable.ilustracion_gato
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Nube",
            tipoCuidado = "Veterinario",
            notas = "Revisión rutinaria. Llevar su cartilla.",
            fecha = fechaRelativa(2),
            hora = "10:15",
            imagenRecurso = R.drawable.ilustracion_conejo
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Luna",
            tipoCuidado = "Medicación",
            notas = "Dosis de ejemplo marcada como realizada.",
            fecha = fechaRelativa(-1),
            hora = "20:00",
            imagenRecurso = R.drawable.ilustracion_perro,
            realizado = true
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Kiwi",
            tipoCuidado = "Alimentación",
            notas = "Fruta fresca y agua limpia para el loro.",
            fecha = fechaRelativa(0),
            hora = "16:30",
            imagenRecurso = R.drawable.ilustracion_loro
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Tina",
            tipoCuidado = "Higiene",
            notas = "Limpiar el terrario y comprobar la zona de calor.",
            fecha = fechaRelativa(1),
            hora = "10:00",
            imagenRecurso = R.drawable.ilustracion_tortuga
        ))
        insertar(CuidadoMascota(
            nombreMascota = "Chispa",
            tipoCuidado = "Juego",
            notas = "Un rato de actividad en su espacio seguro.",
            fecha = fechaRelativa(2),
            hora = "18:00",
            imagenRecurso = R.drawable.ilustracion_hamster
        ))
    }
}
