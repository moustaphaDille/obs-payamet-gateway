package org.moustapha.paygate.provider;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Provider {
    AIRTEL_MONEY("airtel_money"),
    MY_NITA("my_nita"),
    AMANATA("amanata"),
    VISA("visa");

    private String value;
}
