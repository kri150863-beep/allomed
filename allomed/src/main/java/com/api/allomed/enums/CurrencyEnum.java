package com.api.allomed.enums;

import lombok.Getter;

@Getter
public enum CurrencyEnum {
    
    USD("United States Dollar", "USD", "$"),
    EUR("Euro", "EUR", "€"),
    MUR("Mauritian Rupee", "MUR", "₨"),
    CNY("Chinese Yuan", "CNY", "¥"),
    JPY("Japanese Yen", "JPY", "¥"),
    GBP("British Pound Sterling", "GBP", "£"),
    CHF("Swiss Franc", "CHF", "CHF"),
    CAD("Canadian Dollar", "CAD", "$"),
    AUD("Australian Dollar", "AUD", "$"),
    HKD("Hong Kong Dollar", "HKD", "HK$"),
    KRW("South Korean Won", "KRW", "₩"),
    INR("Indian Rupee", "INR", "₹"),
    SGD("Singapore Dollar", "SGD", "S$"),
    RUB("Russian Ruble", "RUB", "₽");

    private final String name;
    private final String code;
    private final String symbol;

    CurrencyEnum(String name, String code, String symbol) {
        this.name = name;
        this.code = code;
        this.symbol = symbol;
    }

}
