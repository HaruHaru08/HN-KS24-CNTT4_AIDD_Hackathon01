package com.pawcare.service;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.exception.ApiException;
import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.RescheduleLogRepository;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {
    private final StayRepository stayRepository;
    private final RescheduleLogRepository rescheduleLogRepository;
    private final String configuredToday;

    public StayService(StayRepository stayRepository,
            RescheduleLogRepository rescheduleLogRepository,
            @Value("${pawcare.today:2026-12-20}") String configuredToday) {
        this.stayRepository = stayRepository;
        this.rescheduleLogRepository = rescheduleLogRepository;
        this.configuredToday = configuredToday;
    }

    public List<Stay> listStays(String rawPetName, String rawStatus) {
        String petName = normalizePetName(rawPetName);
        StayStatus status = parseStatus(rawStatus);

        if (petName == null && status == null) {
            return stayRepository.findAllByOrderByIdAsc();
        }
        return stayRepository.search(petName, status);
    }

    public List<Stay> getStays(String rawPetName, String rawStatus) {
        return listStays(rawPetName, rawStatus);
    }

    private String normalizePetName(String rawPetName) {
        if (rawPetName == null) {
            return null;
        }
        String trimmed = rawPetName.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private StayStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        String normalized = rawStatus.trim().toUpperCase();
        try {
            return StayStatus.valueOf(normalized);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid status. Status must be BOOKED, CANCELLED, or COMPLETED");
        }
    }

    public Stay createStay(CreateStayRequest request) {
        if (request == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        String petName = normalizeRequiredText(request.getPetName(), "Pet name is required");
        String ownerName = normalizeRequiredText(request.getOwnerName(), "Owner name is required");

        String kennelType = normalizeRequiredText(request.getKennelType(), "Kennel type is required").toUpperCase();
        if (!kennelType.equals("SMALL") && !kennelType.equals("LARGE")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Kennel type must be SMALL or LARGE");
        }

        Integer nights = request.getNights();
        if (nights == null || nights < 1 || nights > 30) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nights must be an integer from 1 to 30");
        }

        LocalDate checkInDate = parseStrictDate(request.getCheckInDate(), "checkInDate");
        LocalDate today = parseStrictDate(configuredToday, "configured TODAY");
        if (checkInDate.isBefore(today)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "checkInDate cannot be before TODAY");
        }

        long bookedCount = stayRepository.countByCheckInDateAndKennelTypeAndStatus(
                checkInDate, kennelType, StayStatus.BOOKED);
        if (bookedCount >= 4) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "No available capacity for " + kennelType + " kennel on " + checkInDate);
        }

        int pricePerNight = kennelType.equals("SMALL") ? 200000 : 250000;

        Stay stay = new Stay();
        stay.setPetName(petName);
        stay.setOwnerName(ownerName);
        stay.setKennelType(kennelType);
        stay.setCheckInDate(checkInDate);
        stay.setNights(nights);
        stay.setTotalPrice(pricePerNight * nights);
        stay.setStatus(StayStatus.BOOKED);
        return stayRepository.save(stay);
    }

    private String normalizeRequiredText(String rawText, String errorMessage) {
        String trimmed = rawText == null ? null : rawText.trim();
        if (trimmed == null || trimmed.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, errorMessage);
        }
        return trimmed;
    }

    private LocalDate parseStrictDate(String dateString, String fieldName) {
        if (dateString == null || dateString.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    fieldName + " is required in the format YYYY-MM-DD");
        }

        String normalized = dateString.trim();
        if (!normalized.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    fieldName + " must be in the format YYYY-MM-DD");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);
        try {
            return LocalDate.parse(dateString, formatter);
        } catch (DateTimeParseException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Invalid " + fieldName + ". Must be in the format uuuu-MM-dd");
        }
    }

    public Stay cancelStay(Long stayId) {
        Stay stay = stayRepository.findById(stayId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stay not found"));

        if (stay.getStatus() != StayStatus.BOOKED) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only BOOKED stays can be cancelled");
        }

        stay.setStatus(StayStatus.CANCELLED);
        return stayRepository.save(stay);
    }

    @Transactional
    public RescheduleResponse rescheduleStay(Long stayId, RescheduleRequest request) {
        if (request == null || request.getNewDate() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "newDate is required");
        }

        Stay stay = stayRepository.findById(stayId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Stay not found"));

        if (stay.getStatus() != StayStatus.BOOKED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED stays can be rescheduled");
        }
        if (stay.getRescheduleCount() == null) {
            stay.setRescheduleCount(0);
        }
        if (stay.getRescheduleCount() >= 2) {
            throw new ApiException(HttpStatus.CONFLICT, "Maximum reschedule limit reached");
        }

        LocalDate today = parseStrictDate(configuredToday, "configured TODAY");
        LocalDate oldDate = stay.getCheckInDate();
        LocalDate newDate = parseStrictDate(request.getNewDate(), "newDate");

        if (newDate.isBefore(today)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "newDate cannot be before TODAY");
        }
        if (newDate.equals(oldDate)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "newDate must be different from the current check-in date");
        }

        long daysBeforeOldDate = java.time.temporal.ChronoUnit.DAYS.between(today, oldDate);
        if (daysBeforeOldDate < 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Stay has passed its check-in date");
        }

        long usedCapacity = stayRepository.countByCheckInDateAndKennelTypeAndStatus(
                newDate, stay.getKennelType(), StayStatus.BOOKED);
        if (usedCapacity >= 4) {
            throw new ApiException(HttpStatus.CONFLICT, "New date is at full capacity");
        }

        int fee;
        if (daysBeforeOldDate == 0) {
            fee = (int) Math.round(stay.getTotalPrice() * 0.30);
        } else if (daysBeforeOldDate <= 2) {
            fee = (int) Math.round(stay.getTotalPrice() * 0.15);
        } else {
            fee = 0;
        }

        stay.setCheckInDate(newDate);
        stay.setRescheduleCount(stay.getRescheduleCount() + 1);
        if (stay.getTotalFee() == null) {
            stay.setTotalFee(0);
        }
        stay.setTotalFee(stay.getTotalFee() + fee);
        Stay savedStay = stayRepository.save(stay);

        RescheduleLog log = new RescheduleLog();
        log.setStay(savedStay);
        log.setOldDate(oldDate);
        log.setNewDate(newDate);
        log.setDaysBefore((int) daysBeforeOldDate);
        log.setFee(fee);
        log.setPerformedOn(today);
        rescheduleLogRepository.save(log);

        List<RescheduleLog> history = rescheduleLogRepository.findByStayIdOrderByIdAsc(savedStay.getId());
        return new RescheduleResponse(savedStay, fee, history);
    }

    public List<RescheduleLog> getRescheduleHistory(Long stayId) {
        if (!stayRepository.existsById(stayId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Stay not found");
        }
        return rescheduleLogRepository.findByStayIdOrderByIdAsc(stayId);
    }
}
