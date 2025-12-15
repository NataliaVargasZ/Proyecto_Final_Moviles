package com.example.proyecto_final_moviles.walker

/**
 * Estados posibles de un paseo.
 *
 * PENDING   -> el dueño creó el paseo, pero el paseador aún no responde
 * ACCEPTED  -> el paseador aceptó el paseo
 * REJECTED  -> el paseador rechazó el paseo
 * ONGOING   -> el paseo está en curso (el paseador ya lo inició)
 * FINISHED  -> el paseo terminó
 */
enum class Status {
    PENDING,
    ACCEPTED,
    REJECTED,
    ONGOING,
    FINISHED
}