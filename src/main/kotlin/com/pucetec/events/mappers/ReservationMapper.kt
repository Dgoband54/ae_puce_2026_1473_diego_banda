package com.pucetec.events.mappers

import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation

fun Reservation.toResponse() = ReservationResponse(
    id = id,
    attendee = attendee.toResponse(),
    event = event.toResponse(),
    status = status,
    createdAt = createdAt
)
