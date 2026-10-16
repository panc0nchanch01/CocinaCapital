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

    fun validarEmail(email: String): ValidationResult {
        val emailClean = email.trim()
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()
        return if (emailClean.isBlank()) {
            ValidationResult(false, "El correo electrónico no puede estar vacío.")
        } else if (!emailClean.matches(emailRegex)) {
            ValidationResult(false, "Ingresa un correo electrónico válido (ejemplo@dominio.com).")
        } else {
            ValidationResult(true)
        }
    }

    fun validarContrasena(contrasena: String): ValidationResult {
        return if (contrasena.isBlank()) {
            ValidationResult(false, "La contraseña no puede estar vacía.")
        } else if (contrasena.length < 4) {
            ValidationResult(false, "La contraseña debe tener al menos 4 caracteres.")
        } else {
            ValidationResult(true)
        }
    }

    fun validarNombre(nombre: String): ValidationResult {
        return if (nombre.isBlank()) {
            ValidationResult(false, "El nombre completo es obligatorio.")
        } else {
            ValidationResult(true)
        }
    }
}
