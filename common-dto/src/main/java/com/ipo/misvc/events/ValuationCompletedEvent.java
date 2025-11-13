package com.ipo.misvc.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValuationCompletedEvent implements Serializable {
    private String ipoId;
    private double valuationAmount;
    private String currency;
}