package com.pucetec.events.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BlankFieldException::class)
    fun handleBlankFieldException(ex: BlankFieldException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Blank field", "Validation")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

    @ExceptionHandler(InvalidCapacityException::class)
    fun handleInvalidCapacityException(ex: InvalidCapacityException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Invalid capacity", "Validation")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
    }

    @ExceptionHandler(AttendeeNotFoundException::class)
    fun handleAttendeeNotFoundException(ex: AttendeeNotFoundException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Attendee not found", "Database")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(EventNotFoundException::class)
    fun handleEventNotFoundException(ex: EventNotFoundException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Event not found", "Database")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFoundException(ex: ReservationNotFoundException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Reservation not found", "Database")
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response)
    }

    @ExceptionHandler(SoldOutException::class)
    fun handleSoldOutException(ex: SoldOutException): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Event is sold out", "BusinessLogic")
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response)
    }

    @ExceptionHandler(ReservationLimitExceededException::class)
    fun handleReservationLimitExceededException(
        ex: ReservationLimitExceededException
    ): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Reservation limit exceeded", "BusinessLogic")
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response)
    }

    @ExceptionHandler(ReservationAlreadyCancelledException::class)
    fun handleReservationAlreadyCancelledException(
        ex: ReservationAlreadyCancelledException
    ): ResponseEntity<ExceptionResponse> {
        val response = ExceptionResponse(ex.message ?: "Reservation already cancelled", "BusinessLogic")
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response)
    }
}
