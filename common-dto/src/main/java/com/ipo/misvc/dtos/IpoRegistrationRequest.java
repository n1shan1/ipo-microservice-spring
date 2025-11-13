package com.ipo.misvc.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IpoRegistrationRequest implements Serializable {
    private String companyName;
    private String documentUrl;
}