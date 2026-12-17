package com.pawcare.controller;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.dto.RescheduleRequest;
import com.pawcare.dto.RescheduleResponse;
import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import com.pawcare.service.StayService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stays")
public class StayController {
    private final StayService stayService;

    public StayController(StayService stayService) {
        this.stayService = stayService;
    }

    @GetMapping
    public List<Stay> listStays(
            @RequestParam(required = false, name = "petName") String petName,
            @RequestParam(required = false, name = "status") String status) {
        return stayService.listStays(petName, status);
    }

    @PostMapping
    public ResponseEntity<Stay> createStay(@RequestBody CreateStayRequest request) {
        Stay stay = stayService.createStay(request);
        return new ResponseEntity<>(stay, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Stay> cancelStay(@PathVariable Long id) {
        Stay stay = stayService.cancelStay(id);
        return new ResponseEntity<>(stay, HttpStatus.OK);
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<RescheduleResponse> rescheduleStay(@PathVariable Long id,
            @RequestBody RescheduleRequest request) {
        return ResponseEntity.ok(stayService.rescheduleStay(id, request));
    }

    @GetMapping("/{id}/reschedules")
    public ResponseEntity<List<RescheduleLog>> getRescheduleHistory(@PathVariable Long id) {
        return ResponseEntity.ok(stayService.getRescheduleHistory(id));
    }
}
