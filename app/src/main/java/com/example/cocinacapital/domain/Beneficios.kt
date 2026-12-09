package com.example.cocinacapital.domain

import com.example.cocinacapital.data.room.*

object Beneficios {
    fun especialidadCoincide(especialidad: String, filtro: String) =
        filtro.isBlank() || filtro == "Todas" || especialidad.contains(filtro, ignoreCase = true) ||
            filtro.contains(especialidad, ignoreCase = true)

    fun incluir(distancia: Double, radio: Double, especialidad: String, filtro: String) =
        distancia <= radio && especialidadCoincide(especialidad, filtro)

    fun comprar(usuario: UsuarioEntity, local: LocalEntity): Pair<UsuarioEntity, TicketEntity> {
        require(local.valorConTicket > 0 && usuario.saldo >= local.valorConTicket)
        val ticket = TicketEntity(
            usuarioId = usuario.id,
            localNombre = local.nombre,
            localDireccion = local.direccion,
            codigoManual = "CC-${(1000..9999).random()}-V",
            montoConsumo = local.valorConsumo,
            montoTicket = local.valorConTicket
        )
        return usuario.copy(saldo = usuario.saldo - local.valorConTicket,
            ticketsActivos = usuario.ticketsActivos + 1) to ticket
    }
}
