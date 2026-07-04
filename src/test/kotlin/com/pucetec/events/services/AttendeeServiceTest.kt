package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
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

@ExtendWith(MockitoExtension::class)
class AttendeeServiceTest {

    @Mock
    lateinit var attendeeRepository: AttendeeRepository

    @InjectMocks
    lateinit var attendeeService: AttendeeService

    @Test
    fun `createAttendee returns response when request is valid`() {
        val request = AttendeeRequest(name = "Juan", email = "juan@example.com")
        val savedAttendee = Attendee(id = 1L, name = "Juan", email = "juan@example.com")

        `when`(attendeeRepository.save(any(Attendee::class.java))).thenReturn(savedAttendee)

        val response = attendeeService.createAttendee(request)

        assertEquals(1L, response.id)
        assertEquals("Juan", response.name)
        assertEquals("juan@example.com", response.email)
        verify(attendeeRepository).save(any(Attendee::class.java))
    }

    @Test
    fun `createAttendee throws BlankFieldException when name is blank`() {
        val request = AttendeeRequest(name = " ", email = "juan@example.com")

        assertThrows<BlankFieldException> { attendeeService.createAttendee(request) }
        verifyNoInteractions(attendeeRepository)
    }

    @Test
    fun `createAttendee throws BlankFieldException when email is blank`() {
        val request = AttendeeRequest(name = "Juan", email = "")

        assertThrows<BlankFieldException> { attendeeService.createAttendee(request) }
        verifyNoInteractions(attendeeRepository)
    }
}
