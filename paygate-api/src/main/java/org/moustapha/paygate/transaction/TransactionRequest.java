package org.moustapha.paygate.transaction;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.moustapha.paygate.provider.Provider;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionRequest {
    @NotNull
    @DecimalMin("0.0.1")
    private BigDecimal amount;

    @NotBlank
    private String currency;

    @NotBlank
    private String merchantId;

    @NotNull
    private Provider provider;
}
