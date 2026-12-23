package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.LoanRequestCreate;
import edu.sst.campusequipmentlending.dto.LoanResponse;
import edu.sst.campusequipmentlending.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LoanResponse> create(
            @Valid @RequestBody LoanRequestCreate request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.create(request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<LoanResponse>> findMyLoans() {
        return ResponseEntity.ok(loanService.findMyLoans());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','STAFF')")
    public ResponseEntity<LoanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.findById(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LoanResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.cancel(id));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<LoanResponse>> findPending() {
        return ResponseEntity.ok(loanService.findPending());
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LoanResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.approve(id));
    }

    @PatchMapping("/{id}/decline")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LoanResponse> decline(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.decline(id));
    }

    @PatchMapping("/{id}/pickup")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LoanResponse> recordPickup(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.recordPickup(id));
    }

    @PatchMapping("/{id}/return")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LoanResponse> recordReturn(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.recordReturn(id));
    }
}
