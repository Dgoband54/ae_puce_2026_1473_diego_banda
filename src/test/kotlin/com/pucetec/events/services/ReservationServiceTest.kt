package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.AttendeeNotFoundException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.ReservationAlreadyCancelledException
import com.pucetec.events.exceptions.ReservationLimitExceededException
import com.pucetec.events.exceptions.ReservationNotFoundException
import com.pucetec.events.exceptions.SoldOutException
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.any
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class ReservationServiceTest {

    @Mock
    lateinit var reservationRepository: ReservationRepository

    @Mock
    lateinit var attendeeRepository: AttendeeRepository

    @Mock
    lateinit var eventRepository: EventRepository

    @InjectMocks
    lateinit var reservationService: ReservationService

    @Test
    fun `createReservation creates active reservation and decrements available tickets`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 5)
        val savedReservation = Reservation(
            id = 3L,
            attendee = attendee,
            event = event.copyWithAvailableTickets(4),
            status = "ACTIVE",
            createdAt = LocalDateTime.now()
        )

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.countByAttendeeIdAndStatus(1L, "ACTIVE")).thenReturn(3)
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(savedReservation)

        val response = reservationService.createReservation(request)

        assertEquals(3L, response.id)
        assertEquals("ACTIVE", response.status)
        assertEquals(4, response.event.availableTickets)
        verify(eventRepository).save(any(Event::class.java))
        verify(reservationRepository).save(any(Reservation::class.java))
    }

    @Test
    fun `createReservation throws AttendeeNotFoundException when attendee does not exist`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<AttendeeNotFoundException> { reservationService.createReservation(request) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `createReservation throws EventNotFoundException when event does not exist`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.empty())

        assertThrows<EventNotFoundException> { reservationService.createReservation(request) }
        verifyNoInteractions(reservationRepository)
    }

    @Test
    fun `createReservation throws SoldOutException when event has no tickets`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 0)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))

        assertThrows<SoldOutException> { reservationService.createReservation(request) }
        verifyNoInteractions(reservationRepository)
    }

    @Test
    fun `createReservation throws ReservationLimitExceededException when attendee has four active reservations`() {
        val request = ReservationRequest(attendeeId = 1L, eventId = 2L)
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 5)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(2L)).thenReturn(Optional.of(event))
        `when`(reservationRepository.countByAttendeeIdAndStatus(1L, "ACTIVE")).thenReturn(4)

        assertThrows<ReservationLimitExceededException> { reservationService.createReservation(request) }
    }

    @Test
    fun `cancelReservation cancels active reservation and increments available tickets`() {
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(
            id = 3L,
            attendee = attendee,
            event = event,
            status = "ACTIVE",
            createdAt = LocalDateTime.now()
        )
        val savedReservation = Reservation(
            id = 3L,
            attendee = attendee,
            event = event.copyWithAvailableTickets(6),
            status = "CANCELLED",
            createdAt = reservation.createdAt
        )

        `when`(reservationRepository.findById(3L)).thenReturn(Optional.of(reservation))
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(savedReservation)

        val response = reservationService.cancelReservation(3L)

        assertEquals("CANCELLED", response.status)
        assertEquals(6, response.event.availableTickets)
        verify(eventRepository).save(any(Event::class.java))
        verify(reservationRepository).save(any(Reservation::class.java))
    }

    @Test
    fun `cancelReservation throws ReservationNotFoundException when reservation does not exist`() {
        `when`(reservationRepository.findById(3L)).thenReturn(Optional.empty())

        assertThrows<ReservationNotFoundException> { reservationService.cancelReservation(3L) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `cancelReservation throws ReservationAlreadyCancelledException when reservation is cancelled`() {
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(
            id = 3L,
            attendee = attendee,
            event = event,
            status = "CANCELLED",
            createdAt = LocalDateTime.now()
        )

        `when`(reservationRepository.findById(3L)).thenReturn(Optional.of(reservation))

        assertThrows<ReservationAlreadyCancelledException> { reservationService.cancelReservation(3L) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `getAllReservations returns mapped reservations`() {
        val attendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")
        val event = Event(id = 2L, name = "Concierto", venue = "Coliseo", totalTickets = 10, availableTickets = 5)
        val reservation = Reservation(
            id = 3L,
            attendee = attendee,
            event = event,
            status = "ACTIVE",
            createdAt = LocalDateTime.now()
        )

        `when`(reservationRepository.findAll()).thenReturn(listOf(reservation))

        val response = reservationService.getAllReservations()

        assertEquals(1, response.size)
        assertEquals("ACTIVE", response.first().status)
    }

    private fun Event.copyWithAvailableTickets(availableTickets: Int) = Event(
        id = id,
        name = name,
        venue = venue,
        totalTickets = totalTickets,
        availableTickets = availableTickets
    )
}
