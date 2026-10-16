package com.example.cocinacapital.utils

object Validaciones {
    data class ValidationResult(
        val exitoso: Boolean,
        val mensajeError: String? = null
    )

    fun validarCantidadPersonas(cantidad: Int): ValidationResult {
        return if (cantidad in 1..20) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "El grupo debe ser entre 1 y 20 personas.")
        }
    }

    fun validarEspecialidad(especialidad: String): ValidationResult {
        return if (especialidad.isNotBlank()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Debes seleccionar una especialidad.")
        }
    }
}