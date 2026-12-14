package org.moustapha.paygate.provider;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProviderException  extends RuntimeException{
    private String reason;
    public ProviderException(String reason) {
        super(reason);
        this.reason = reason;
    }
}
