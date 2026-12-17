package com.pawcare.service;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.exception.ApiException;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class StayService {
    private final StayRepository stayRepository;
    private final String configuredToday;

    public StayService(StayRepository stayRepository,
            @Value("${pawcare.today:2026-12-20}") String configuredToday) {
        this.stayRepository = stayRepository;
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
}
