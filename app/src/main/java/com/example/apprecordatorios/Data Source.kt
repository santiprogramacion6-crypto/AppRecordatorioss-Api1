package com.example.apprecordatorios

object DataSource {

    // Set: Almacena categorías únicas garantizando que no existan duplicados
    val categoriasUnicas: Set<String> = setOf("Trabajo", "Personal", "Salud", "Estudio")

    // Map: Asocia cada categoría con una etiqueta o color descriptivo (clave -> valor)
    val mapaColoresCategorias: Map<String, String> = mapOf(
        "Trabajo" to "Azul",
        "Personal" to "Verde",
        "Salud" to "Rojo",
        "Estudio" to "Naranja"
    )

    // List: Almacena la lista principal de objetos de tipo recordatorio
    val recordatoriosSimulados: List<Recordatorio> = listOf(
        Recordatorio(id = "1", userId = "default", titulo = "Revisar informe mensual", categoria = "Trabajo", prioridad = Prioridad.ALTA, completado = false, descripcion = "Entregar antes del viernes"),
        Recordatorio(id = "2", userId = "default", titulo = "Comprar medicamentos", categoria = "Salud", prioridad = Prioridad.MEDIA, completado = false),
        Recordatorio(id = "3", userId = "default", titulo = "Clase de programación mobile", categoria = "Estudio", prioridad = Prioridad.ALTA, completado = true, descripcion = "Repasar Jetpack Compose"),
        Recordatorio(id = "4", userId = "default", titulo = "Pagar servicios", categoria = "Personal", prioridad = Prioridad.BAJA, completado = false)
    )
}