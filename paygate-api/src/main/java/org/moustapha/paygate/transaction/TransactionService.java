package org.moustapha.paygate.transaction;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.moustapha.paygate.provider.ProviderException;
import org.moustapha.paygate.provider.ProviderSimulator;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class TransactionService {
    private final MeterRegistry meterRegistry;
    private final Timer duration;
    private final ProviderSimulator providerSimulator;

    public TransactionService(MeterRegistry meterRegistry, ProviderSimulator providerSimulator) {
        this.meterRegistry = meterRegistry;
        this.providerSimulator = providerSimulator;
        this.duration = Timer.builder("transaction.duration")
                .publishPercentileHistogram()
                .register(meterRegistry);

    }

    public ResponseEntity<Map<String, String>> create(TransactionRequest request) {
     String  transactionId = UUID.randomUUID().toString();
        var sample =  Timer.start();
        meterRegistry.counter(
                "transaction.initieted",
                "provider", request.getProvider().getValue(),
                "merchant", request.getMerchantId()
        ).increment();
        log.atInfo()
                .addKeyValue("provider", request.getProvider().getValue())
                .addKeyValue("merchant", request.getMerchantId())
                .addKeyValue("transaction", transactionId)
                .log("Initiation d'une transaction");
        try {
         this.providerSimulator.call(request.getProvider(), transactionId);
         log.atInfo()
                 .addKeyValue("provider", request.getProvider().getValue())
                 .addKeyValue("merchant", request.getMerchantId())
                 .addKeyValue("transaction", transactionId)
                         .log("Appel au fournisseur");
         return ResponseEntity
                 .status(200)
                 .body( Map.of(
                 "id", transactionId,
                 "status", "captured"
         ));
     } catch (ProviderException e) {
            log.atError()
                    .addKeyValue("raison", e.getReason())
                    .addKeyValue("provider", request.getProvider().getValue())
                    .addKeyValue("merchant", request.getMerchantId())
                    .addKeyValue("transaction", transactionId)
                    .log("Paiement refuse");
         meterRegistry.counter(
                 "transaction.failed",
                 "reason", e.getReason(),
                 "provider", request.getProvider().getValue(),
                 "merchant", request.getMerchantId()
         ).increment();
         return ResponseEntity
                 .status(502)
                 .body( Map.of(
                         "id", transactionId,
                         "status", "captured"
                 ));
     }finally {
         sample.stop(duration);

     }
    }
}
