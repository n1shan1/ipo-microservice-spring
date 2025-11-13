package com.ipo.misvc.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceCheckedEvent implements Serializable {
    private String ipoId;
    private boolean isCompliant;
    private String reason;
}