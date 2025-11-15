package com.KAMKEAPP.DTOs;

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

    // --- Customer info ---
    private Long customerId;
    private String customerName;
    private String customerMobileNo;
    private String customerEmail;
    private String customerAddress;

    // --- Service provider info ---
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

    // --- Service info ---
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

    // --- Quotation-related work details ---
    private Long quotationId;
    private List<WorkDetail> workIsFor;
    private List<WorkDetail> installationWork;
    private List<WorkDetail> repairingOrMaintenanceWork;
    private List<WorkDetail> consultantRequiredFor;
    private List<WorkDetail> extraCharges;

    private Double providerQuotedPrice;
    private Double quotationVisitChagre;
    
     private LocalDateTime createdAt;
     
     private LocalDateTime updatedAt;
    
 // Convert Entity → DTO with all nested fields populated
    public static QuoteRequestFullDTO toDTO(QuoteRequest entity) {
        if (entity == null) return null;

        QuoteRequestFullDTO dto = new QuoteRequestFullDTO();

        // --- Customer info ---
        Customer cust = entity.getCustomer();
        if (cust != null) {
            dto.setCustomerId(cust.getId());
            dto.setCustomerName(cust.getName());
            dto.setCustomerMobileNo(cust.getMobileNo());
            dto.setCustomerEmail(cust.getEmail());
            dto.setCustomerAddress(cust.getAddress());
        }

        // --- Service provider info ---
        ServiceProvider sp = entity.getServiceProvider();
        if (sp != null) {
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

        // --- Service info ---
        Service service = entity.getService();
        if (service != null) {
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

        // --- Quotation related ---
        dto.setQuotationId(entity.getId());
        dto.setWorkIsFor(copyWorkDetails(entity.getWorkIsFor()));
        dto.setInstallationWork(copyWorkDetails(entity.getInstallationWork()));
        dto.setRepairingOrMaintenanceWork(copyWorkDetails(entity.getRepairingOrMaintenanceWork()));
        dto.setConsultantRequiredFor(copyWorkDetails(entity.getConsultantRequiredFor()));
        dto.setExtraCharges(entity.getExtraCharges());
        dto.setProviderQuotedPrice(entity.getProviderQuotedPrice());
        dto.setQuotationVisitChagre(entity.getVisitCharge());
        
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Utility method to safely copy embedded work details to prevent nulls
    private static List<WorkDetail> copyWorkDetails(List<WorkDetail> source) {
        if (source == null) return Collections.emptyList();
        return source.stream()
                .map(w -> new WorkDetail(w.getName(), w.getUnit(), w.getPrice()))
                .collect(Collectors.toList());
    }

    // Getters and setters for all fields
    
    

    public Long getCustomerId() {
        return customerId;
    }

    public List<String> getQualification() {
		return qualification;
	}

	public void setQualification(List<String> qualification) {
		this.qualification = qualification;
	}

	public List<String> getSpRegMembership() {
		return spRegMembership;
	}

	public void setSpRegMembership(List<String> spRegMembership) {
		this.spRegMembership = spRegMembership;
	}

	public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobileNo() {
        return customerMobileNo;
    }

    public void setCustomerMobileNo(String customerMobileNo) {
        this.customerMobileNo = customerMobileNo;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public Long getProviderId() {
        return providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getPropritername() {
        return propritername;
    }

    public void setPropritername(String propritername) {
        this.propritername = propritername;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTypeOfProfession() {
        return typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public String getModeOfService() {
        return modeOfService;
    }

    public void setModeOfService(String modeOfService) {
        this.modeOfService = modeOfService;
    }

    public String getTeamOf() {
        return teamOf;
    }

    public void setTeamOf(String teamOf) {
        this.teamOf = teamOf;
    }

    public String getAvailibility() {
        return availibility;
    }

    public void setAvailibility(String availibility) {
        this.availibility = availibility;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getExperiance() {
        return experiance;
    }

    public void setExperiance(String experiance) {
        this.experiance = experiance;
    }

    public String getProviderRange() {
        return providerRange;
    }

    public void setProviderRange(String providerRange) {
        this.providerRange = providerRange;
    }

    public String getServiceVisitCharge() {
        return serviceVisitCharge;
    }

    public void setServiceVisitCharge(String serviceVisitCharge) {
        this.serviceVisitCharge = serviceVisitCharge;
    }

    public String getRateList() {
        return rateList;
    }

    public void setRateList(String rateList) {
        this.rateList = rateList;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getExpertise() {
        return expertise;
    }

    public void setExpertise(List<String> expertise) {
        this.expertise = expertise;
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(Long quotationId) {
        this.quotationId = quotationId;
    }

    public List<WorkDetail> getWorkIsFor() {
        return workIsFor;
    }

    public void setWorkIsFor(List<WorkDetail> workIsFor) {
        this.workIsFor = workIsFor;
    }

    public List<WorkDetail> getInstallationWork() {
        return installationWork;
    }

    public void setInstallationWork(List<WorkDetail> installationWork) {
        this.installationWork = installationWork;
    }

    public List<WorkDetail> getRepairingOrMaintenanceWork() {
        return repairingOrMaintenanceWork;
    }

    public void setRepairingOrMaintenanceWork(List<WorkDetail> repairingOrMaintenanceWork) {
        this.repairingOrMaintenanceWork = repairingOrMaintenanceWork;
    }

    public List<WorkDetail> getConsultantRequiredFor() {
        return consultantRequiredFor;
    }

    public void setConsultantRequiredFor(List<WorkDetail> consultantRequiredFor) {
        this.consultantRequiredFor = consultantRequiredFor;
    }

    public List<WorkDetail> getExtraCharges() {
        return extraCharges;
    }

    public void setExtraCharges(List<WorkDetail> extraCharges) {
        this.extraCharges = extraCharges;
    }

    public Double getProviderQuotedPrice() {
        return providerQuotedPrice;
    }

    public void setProviderQuotedPrice(Double providerQuotedPrice) {
        this.providerQuotedPrice = providerQuotedPrice;
    }

    public Double getQuotationVisitChagre() {
        return quotationVisitChagre;
    }

    public void setQuotationVisitChagre(Double quotationVisitChagre) {
        this.quotationVisitChagre = quotationVisitChagre;
    }

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
    
    
}
