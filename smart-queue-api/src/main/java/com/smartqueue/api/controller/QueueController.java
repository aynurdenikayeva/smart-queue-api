package com.smartqueue.api.controller;

import com.smartqueue.api.dto.QueueRequest;
import com.smartqueue.api.dto.QueueResponse;
import com.smartqueue.api.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/queue")
public class QueueController {
    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }
    @PostMapping
    public ResponseEntity<QueueResponse> addCustomer(
            @Valid @RequestBody QueueRequest request) {

        QueueResponse response =
                queueService.addCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping
    public ResponseEntity<List<QueueResponse>> getAllCustomers() {

        return ResponseEntity.ok(
                queueService.getAllWaitingCustomers()
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<QueueResponse> getCustomer(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                queueService.getCustomerById(id)
        );
    }
    @PostMapping("/next")
    public ResponseEntity<QueueResponse> callNextCustomer() {

        return ResponseEntity.ok(
                queueService.callNextCustomer()
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable Long id) {

        queueService.removeCustomer(id);

        return ResponseEntity.noContent().build();
    }
}
