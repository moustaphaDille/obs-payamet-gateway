package org.moustapha.paygate.transaction;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.moustapha.paygate.provider.ProviderException;
import org.moustapha.paygate.provider.ProviderSimulator;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;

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
        try {
         this.providerSimulator.call(request.getProvider());

         return ResponseEntity
                 .status(200)
                 .body( Map.of(
                 "id", transactionId,
                 "status", "captured"
         ));
     } catch (ProviderException e) {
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
