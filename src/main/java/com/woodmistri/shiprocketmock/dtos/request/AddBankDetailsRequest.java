package com.woodmistri.shiprocketmock.dtos.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddBankDetailsRequest {
    @JsonProperty("bank_account_type")
    private String bankAccountType;

    @JsonProperty("beneficiary_name")
    private String beneficiaryName;

    @JsonProperty("bank_ifsc_code")
    private String bankIfscCode;

    @JsonProperty("bank_account_number")
    private String bankAccountNumber;
}
