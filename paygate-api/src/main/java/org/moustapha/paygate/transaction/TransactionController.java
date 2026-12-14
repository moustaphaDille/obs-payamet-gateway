package org.moustapha.paygate.transaction;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping(path = "/api/transactions")
public class TransactionController {
    private TransactionService transactionService;
    @PostMapping
    public ResponseEntity<Map<String, String>> transfert(@RequestBody TransactionRequest request ) {
      return this.transactionService.create(request);
    }
}
