/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.QuoteRequest;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.WorkDetail;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class QuoteRequestFullDTO {
    private Long customerId;
    private String customerName;
    private String customerMobileNo;
    private String customerEmail;
    private String customerAddress;
    private Long providerId;
    private String propritername;
    private String providerName;
    private String mobileNo;
    private String email;
    private String address;
    private String typeOfProfession;
    private String modeOfService;
    private String teamOf;
    private String availibility;
    private Long serviceId;
    private String serviceName;
    private String experiance;
    private List<String> qualification;
    private List<String> spRegMembership;
    private String providerRange;
    private String serviceVisitCharge;
    private String rateList;
    private List<String> skills;
    private List<String> expertise;
    private Long quotationId;
    private List<WorkDetail> workIsFor;
    private List<WorkDetail> installationWork;
    private List<WorkDetail> repairingOrMaintenanceWork;
    private List<WorkDetail> consultantRequiredFor;
    private List<WorkDetail> extraCharges;
    private Double providerQuotedPrice;
    private Double quotationVisitChagre;
    private RequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static QuoteRequestFullDTO toDTO(QuoteRequest entity) {
        Service service;
        ServiceProvider sp;
        if (entity == null) {
            return null;
        }
        QuoteRequestFullDTO dto = new QuoteRequestFullDTO();
        Customer cust = entity.getCustomer();
        if (cust != null) {
            dto.setCustomerId(cust.getId());
            dto.setCustomerName(cust.getName());
            dto.setCustomerMobileNo(cust.getMobileNo());
            dto.setCustomerEmail(cust.getEmail());
            dto.setCustomerAddress(cust.getAddress());
        }
        if ((sp = entity.getServiceProvider()) != null) {
            dto.setProviderId(sp.getId());
            dto.setPropritername(sp.getName());
            dto.setProviderName(sp.getProviderName());
            dto.setMobileNo(sp.getMobileNo());
            dto.setEmail(sp.getEmail());
            dto.setAddress(sp.getAddress());
            dto.setTypeOfProfession(sp.getTypeOfProfession());
            dto.setModeOfService(sp.getModeOfService());
            dto.setTeamOf(sp.getTeamOf());
            dto.setAvailibility(sp.getAvailibility());
        }
        if ((service = entity.getService()) != null) {
            dto.setServiceId(service.getId());
            dto.setServiceName(service.getProviderFor());
            dto.setExperiance(service.getExperiance());
            dto.setQualification(service.getQualification());
            dto.setSpRegMembership(service.getSpRegMembership());
            dto.setProviderRange(service.getProviderRange());
            dto.setServiceVisitCharge(service.getVisitCharge());
            dto.setRateList(service.getRateList());
            dto.setSkills(service.getSkills());
            dto.setExpertise(service.getExpertise());
        }
        dto.setQuotationId(entity.getId());
        dto.setWorkIsFor(QuoteRequestFullDTO.copyWorkDetails(entity.getWorkIsFor()));
        dto.setInstallationWork(QuoteRequestFullDTO.copyWorkDetails(entity.getInstallationWork()));
        dto.setRepairingOrMaintenanceWork(QuoteRequestFullDTO.copyWorkDetails(entity.getRepairingOrMaintenanceWork()));
        dto.setConsultantRequiredFor(QuoteRequestFullDTO.copyWorkDetails(entity.getConsultantRequiredFor()));
        dto.setExtraCharges(entity.getExtraCharges());
        dto.setProviderQuotedPrice(entity.getProviderQuotedPrice());
        dto.setQuotationVisitChagre(entity.getVisitCharge());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    private static List<WorkDetail> copyWorkDetails(List<WorkDetail> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return source.stream().map(w -> new WorkDetail(w.getName(), w.getUnit(), w.getPrice())).collect(Collectors.toList());
    }

    public Long getCustomerId() {
        return this.customerId;
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public List<String> getQualification() {
        return this.qualification;
    }

    public void setQualification(List<String> qualification) {
        this.qualification = qualification;
    }

    public List<String> getSpRegMembership() {
        return this.spRegMembership;
    }

    public void setSpRegMembership(List<String> spRegMembership) {
        this.spRegMembership = spRegMembership;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return this.customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobileNo() {
        return this.customerMobileNo;
    }

    public void setCustomerMobileNo(String customerMobileNo) {
        this.customerMobileNo = customerMobileNo;
    }

    public String getCustomerEmail() {
        return this.customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerAddress() {
        return this.customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public Long getProviderId() {
        return this.providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getPropritername() {
        return this.propritername;
    }

    public void setPropritername(String propritername) {
        this.propritername = propritername;
    }

    public String getProviderName() {
        return this.providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public String getModeOfService() {
        return this.modeOfService;
    }

    public void setModeOfService(String modeOfService) {
        this.modeOfService = modeOfService;
    }

    public String getTeamOf() {
        return this.teamOf;
    }

    public void setTeamOf(String teamOf) {
        this.teamOf = teamOf;
    }

    public String getAvailibility() {
        return this.availibility;
    }

    public void setAvailibility(String availibility) {
        this.availibility = availibility;
    }

    public Long getServiceId() {
        return this.serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return this.serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getExperiance() {
        return this.experiance;
    }

    public void setExperiance(String experiance) {
        this.experiance = experiance;
    }

    public String getProviderRange() {
        return this.providerRange;
    }

    public void setProviderRange(String providerRange) {
        this.providerRange = providerRange;
    }

    public String getServiceVisitCharge() {
        return this.serviceVisitCharge;
    }

    public void setServiceVisitCharge(String serviceVisitCharge) {
        this.serviceVisitCharge = serviceVisitCharge;
    }

    public String getRateList() {
        return this.rateList;
    }

    public void setRateList(String rateList) {
        this.rateList = rateList;
    }

    public List<String> getSkills() {
        return this.skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getExpertise() {
        return this.expertise;
    }

    public void setExpertise(List<String> expertise) {
        this.expertise = expertise;
    }

    public Long getQuotationId() {
        return this.quotationId;
    }

    public void setQuotationId(Long quotationId) {
        this.quotationId = quotationId;
    }

    public List<WorkDetail> getWorkIsFor() {
        return this.workIsFor;
    }

    public void setWorkIsFor(List<WorkDetail> workIsFor) {
        this.workIsFor = workIsFor;
    }

    public List<WorkDetail> getInstallationWork() {
        return this.installationWork;
    }

    public void setInstallationWork(List<WorkDetail> installationWork) {
        this.installationWork = installationWork;
    }

    public List<WorkDetail> getRepairingOrMaintenanceWork() {
        return this.repairingOrMaintenanceWork;
    }

    public void setRepairingOrMaintenanceWork(List<WorkDetail> repairingOrMaintenanceWork) {
        this.repairingOrMaintenanceWork = repairingOrMaintenanceWork;
    }

    public List<WorkDetail> getConsultantRequiredFor() {
        return this.consultantRequiredFor;
    }

    public void setConsultantRequiredFor(List<WorkDetail> consultantRequiredFor) {
        this.consultantRequiredFor = consultantRequiredFor;
    }

    public List<WorkDetail> getExtraCharges() {
        return this.extraCharges;
    }

    public void setExtraCharges(List<WorkDetail> extraCharges) {
        this.extraCharges = extraCharges;
    }

    public Double getProviderQuotedPrice() {
        return this.providerQuotedPrice;
    }

    public void setProviderQuotedPrice(Double providerQuotedPrice) {
        this.providerQuotedPrice = providerQuotedPrice;
    }

    public Double getQuotationVisitChagre() {
        return this.quotationVisitChagre;
    }

    public void setQuotationVisitChagre(Double quotationVisitChagre) {
        this.quotationVisitChagre = quotationVisitChagre;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

