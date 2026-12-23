package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.LoanResponse;
import edu.sst.campusequipmentlending.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/staff/loans")
@PreAuthorize("hasRole('STAFF')")
public class StaffLoanController {

    private final LoanService loanService;

    public StaffLoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LoanResponse>> pending() {
        return ResponseEntity.ok(loanService.findPending());
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<LoanResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.approve(id));
    }

    @PatchMapping("/{id}/decline")
    public ResponseEntity<LoanResponse> decline(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.decline(id));
    }

    @PatchMapping("/{id}/pickup")
    public ResponseEntity<LoanResponse> pickup(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.recordPickup(id));
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<LoanResponse> returnLoan(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.recordReturn(id));
    }
}
