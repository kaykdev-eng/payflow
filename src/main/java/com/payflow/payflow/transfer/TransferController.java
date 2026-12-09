package com.payflow.payflow.transfer;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService service;

    public TransferController (TransferService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create (@RequestBody @Valid TransferRequest entity, @RequestHeader("Idempotency-Key") String idempotencyKey) {
        Transfer transfer = service.register(entity, idempotencyKey);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(transfer.getId())
                .toUri();
        return ResponseEntity.created(uri).body(TransferResponse.from(transfer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getById(@PathVariable Long id) {
        TransferResponse transferResponse = service.getTransferById(id);
        return ResponseEntity.ok(transferResponse);
    }
}
