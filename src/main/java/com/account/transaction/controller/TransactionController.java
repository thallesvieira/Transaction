package com.account.transaction.controller;

import com.account.transaction.dto.TransactionRequest;
import com.account.transaction.service.AccountService;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final AccountService svc;

    public TransactionController(AccountService svc) {this.svc = svc;}

    @PostMapping
    public ResponseEntity<Void> transfer(@RequestBody TransactionRequest req) {
        svc.transfer(req.source_account_id(), req.destination_account_id(), new BigDecimal(req.amount()));
        return ResponseEntity.ok().build();
    }
}
