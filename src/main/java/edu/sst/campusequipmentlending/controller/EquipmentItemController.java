package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class EquipmentItemController {

    private final EquipmentItemService service;

    public EquipmentItemController(EquipmentItemService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<EquipmentItemResponse> create(
            @Valid @RequestBody EquipmentItemCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<EquipmentItemResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<EquipmentItemResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentItemReplaceRequest request) {
        return ResponseEntity.ok(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<EquipmentItemResponse> patch(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentItemPatchRequest request) {
        return ResponseEntity.ok(service.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<EquipmentItemResponse>> searchByTag(
            @RequestParam String tag) {
        return ResponseEntity.ok(service.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<EquipmentItemResponse>> findByOwnerId(
            @PathVariable Long ownerId) {
        return ResponseEntity.ok(service.findByOwnerId(ownerId));
    }

    @PatchMapping("/{id}/retire")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<EquipmentItemResponse> retire(@PathVariable Long id) {
        return ResponseEntity.ok(service.retire(id));
    }

    @GetMapping("/available")
    public ResponseEntity<List<EquipmentItemResponse>> findAvailable(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(service.findAvailable(startDate, endDate, category));
    }
}
