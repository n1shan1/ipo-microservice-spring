package com.ipo.misvc.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IpoRegisteredEvent implements Serializable {
    private String ipoId;
    private String companyName;
    private String documentUrl;
}