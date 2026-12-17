package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.exception.ApiException;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StayServiceTest {
    private final StayRepository stayRepository = mock(StayRepository.class);
    private final StayService stayService = new StayService(stayRepository, "2026-12-20");

    @Test
    void listsAllStaysInAscendingIdOrderWhenNoFilters() {
        List<Stay> stays = List.of(new Stay(), new Stay());
        when(stayRepository.findAllByOrderByIdAsc()).thenReturn(stays);

        assertEquals(stays, stayService.listStays(null, null));
        verify(stayRepository).findAllByOrderByIdAsc();
    }

    @Test
    void trimsPetNameAndFiltersByStatus() {
        List<Stay> stays = List.of(new Stay());
        when(stayRepository.search(eq("milo"), eq(StayStatus.BOOKED))).thenReturn(stays);

        assertEquals(stays, stayService.listStays("  milo  ", " booked "));
        verify(stayRepository).search("milo", StayStatus.BOOKED);
    }

    @Test
    void rejectsInvalidStatus() {
        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.listStays(null, "PENDING"));

        assertEquals(400, exception.getStatus().value());
    }

    @Test
    void createsBookedStayAndCalculatesPrice() {
        CreateStayRequest request = validRequest();
        when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
                LocalDate.of(2026, 12, 24), "SMALL", StayStatus.BOOKED)).thenReturn(2L);
        when(stayRepository.save(any(Stay.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Stay created = stayService.createStay(request);

        assertEquals("Milo", created.getPetName());
        assertEquals(400000, created.getTotalPrice());
        assertEquals(StayStatus.BOOKED, created.getStatus());
    }

    @Test
    void rejectsInvalidCalendarDate() {
        CreateStayRequest request = validRequest();
        request.setCheckInDate("2026-02-31");

        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.createStay(request));
        assertEquals(400, exception.getStatus().value());
    }

    @Test
    void rejectsFullCapacity() {
        CreateStayRequest request = validRequest();
        when(stayRepository.countByCheckInDateAndKennelTypeAndStatus(
                LocalDate.of(2026, 12, 24), "SMALL", StayStatus.BOOKED)).thenReturn(4L);

        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.createStay(request));
        assertEquals(409, exception.getStatus().value());
    }

    @Test
    void cancelsBookedStay() {
        Stay stay = new Stay();
        stay.setId(10L);
        stay.setStatus(StayStatus.BOOKED);
        when(stayRepository.findById(10L)).thenReturn(Optional.of(stay));
        when(stayRepository.save(any(Stay.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Stay cancelled = stayService.cancelStay(10L);

        assertEquals(StayStatus.CANCELLED, cancelled.getStatus());
        verify(stayRepository).save(stay);
    }

    @Test
    void rejectsCancellingAlreadyCancelledStay() {
        Stay stay = new Stay();
        stay.setId(11L);
        stay.setStatus(StayStatus.CANCELLED);
        when(stayRepository.findById(11L)).thenReturn(Optional.of(stay));

        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.cancelStay(11L));

        assertEquals(409, exception.getStatus().value());
    }

    @Test
    void rejectsCancellingMissingStay() {
        when(stayRepository.findById(999L)).thenReturn(Optional.empty());

        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.cancelStay(999L));

        assertEquals(404, exception.getStatus().value());
    }

    @Test
    void rejectsCancellingCompletedStay() {
        Stay stay = new Stay();
        stay.setId(12L);
        stay.setStatus(StayStatus.COMPLETED);
        when(stayRepository.findById(12L)).thenReturn(Optional.of(stay));

        ApiException exception = assertThrows(ApiException.class,
                () -> stayService.cancelStay(12L));

        assertEquals(409, exception.getStatus().value());
    }

    private CreateStayRequest validRequest() {
        CreateStayRequest request = new CreateStayRequest();
        request.setPetName(" Milo ");
        request.setOwnerName("Nguyen Minh Anh");
        request.setKennelType("small");
        request.setCheckInDate("2026-12-24");
        request.setNights(2);
        return request;
    }
}
