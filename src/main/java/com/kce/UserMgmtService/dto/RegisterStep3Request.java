package com.kce.UserMgmtService.dto;

import com.kce.UserMgmtService.model.IdProofType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RegisterStep3Request {

    @NotBlank
    private String email;

    @NotNull
    private IdProofType idProofType;

    @NotBlank
    private String idNumber;

    // ✅ from Document Service
    @NotBlank
    private String idProofDocumentId;

    @NotBlank
    private String idProofUrl;

    // role-specific
    private String barCouncilRegNo;
    private String judicialServiceId;
    private String officeId;

    public RegisterStep3Request() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public IdProofType getIdProofType() { return idProofType; }
    public void setIdProofType(IdProofType idProofType) { this.idProofType = idProofType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getIdProofDocumentId() { return idProofDocumentId; }
    public void setIdProofDocumentId(String idProofDocumentId) { this.idProofDocumentId = idProofDocumentId; }

    public String getIdProofUrl() { return idProofUrl; }
    public void setIdProofUrl(String idProofUrl) { this.idProofUrl = idProofUrl; }

    public String getBarCouncilRegNo() { return barCouncilRegNo; }
    public void setBarCouncilRegNo(String barCouncilRegNo) { this.barCouncilRegNo = barCouncilRegNo; }

    public String getJudicialServiceId() { return judicialServiceId; }
    public void setJudicialServiceId(String judicialServiceId) { this.judicialServiceId = judicialServiceId; }

    public String getOfficeId() { return officeId; }
    public void setOfficeId(String officeId) { this.officeId = officeId; }
}
