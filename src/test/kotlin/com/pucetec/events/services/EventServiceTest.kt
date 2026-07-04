package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.any
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class EventServiceTest {

    @Mock
    lateinit var eventRepository: EventRepository

    @InjectMocks
    lateinit var eventService: EventService

    @Test
    fun `createEvent returns response and initializes available tickets`() {
        val request = EventRequest(name = "Concierto", venue = "Coliseo", totalTickets = 100)
        val savedEvent = Event(id = 1L, name = "Concierto", venue = "Coliseo", totalTickets = 100, availableTickets = 100)

        `when`(eventRepository.save(any(Event::class.java))).thenReturn(savedEvent)

        val response = eventService.createEvent(request)

        assertEquals(1L, response.id)
        assertEquals("Concierto", response.name)
        assertEquals("Coliseo", response.venue)
        assertEquals(100, response.totalTickets)
        assertEquals(100, response.availableTickets)
        verify(eventRepository).save(any(Event::class.java))
    }

    @Test
    fun `createEvent throws BlankFieldException when name is blank`() {
        val request = EventRequest(name = "", venue = "Coliseo", totalTickets = 100)

        assertThrows<BlankFieldException> { eventService.createEvent(request) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `createEvent throws BlankFieldException when venue is blank`() {
        val request = EventRequest(name = "Concierto", venue = " ", totalTickets = 100)

        assertThrows<BlankFieldException> { eventService.createEvent(request) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `createEvent throws InvalidCapacityException when total tickets is less than one`() {
        val request = EventRequest(name = "Concierto", venue = "Coliseo", totalTickets = 0)

        assertThrows<InvalidCapacityException> { eventService.createEvent(request) }
        verifyNoInteractions(eventRepository)
    }

    @Test
    fun `getAllEvents returns mapped events`() {
        val event = Event(id = 1L, name = "Concierto", venue = "Coliseo", totalTickets = 100, availableTickets = 80)

        `when`(eventRepository.findAll()).thenReturn(listOf(event))

        val response = eventService.getAllEvents()

        assertEquals(1, response.size)
        assertEquals(80, response.first().availableTickets)
    }

    @Test
    fun `getEventById returns response when event exists`() {
        val event = Event(id = 1L, name = "Concierto", venue = "Coliseo", totalTickets = 100, availableTickets = 80)

        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        val response = eventService.getEventById(1L)

        assertEquals(1L, response.id)
        assertEquals("Concierto", response.name)
    }

    @Test
    fun `getEventById throws EventNotFoundException when event does not exist`() {
        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows<EventNotFoundException> { eventService.getEventById(1L) }
    }
}
