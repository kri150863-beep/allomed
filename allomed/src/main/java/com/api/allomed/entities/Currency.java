package com.api.allomed.entities;

import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.CurrencyEnum;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Currency {

    @Id
    private String code;
    private String name;
    private String symbol;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    public Currency(CurrencyEnum currencyEnum) {
        this.code = currencyEnum.getCode();
        this.name = currencyEnum.getName();
        this.symbol = currencyEnum.getSymbol();
    }
}
