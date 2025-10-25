package com.campusconnect.portaldocente.infrastructure.adapters.rest.controller;

import com.campusconnect.portaldocente.application.dto.AccountBalanceDto;
import com.campusconnect.portaldocente.application.dto.BalanceTopUpRequest;
import com.campusconnect.portaldocente.application.dto.BalanceTopUpResponse;
import com.campusconnect.portaldocente.application.dto.CanteenReservationDto;
import com.campusconnect.portaldocente.application.dto.StoreOrderDto;
import com.campusconnect.portaldocente.application.service.AccountService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teachers/me")
public class TeacherAccountController {

    private final AccountService accountService;

    public TeacherAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/account/balance")
    public AccountBalanceDto balance() {
        return accountService.getBalance();
    }

    @PutMapping("/account/balance")
    public ResponseEntity<?> topUpBalance(@RequestBody BalanceTopUpRequest request) {
        if (request == null || request.amount() == null) {
            return ResponseEntity.badRequest().body(error("El campo 'amount' es obligatorio."));
        }
        BigDecimal amount = request.amount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(error("El campo 'amount' debe ser un número mayor a 0."));
        }
        try {
            BalanceTopUpResponse response = accountService.topUpBalance(amount);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(error("El campo 'amount' debe ser un número mayor a 0."));
        }
    }

    @GetMapping("/canteen/reservations")
    public List<CanteenReservationDto> reservations() {
        return accountService.getCanteenReservations();
    }

    @GetMapping("/canteen/reservations:export")
    public ResponseEntity<byte[]> reservationsExport() {
        List<CanteenReservationDto> reservations = accountService.getCanteenReservations();
        String csv = accountService.exportReservationsCsv(reservations);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reservations.csv")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/store/orders")
    public List<StoreOrderDto> storeOrders() {
        return accountService.getStoreOrders();
    }

    @GetMapping("/store/orders:export")
    public ResponseEntity<byte[]> storeOrdersExport() {
        List<StoreOrderDto> orders = accountService.getStoreOrders();
        String csv = accountService.exportStoreOrdersCsv(orders);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.csv")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private Map<String, String> error(String details) {
        return Map.of(
                "error", "Solicitud inválida",
                "details", details
        );
    }
}