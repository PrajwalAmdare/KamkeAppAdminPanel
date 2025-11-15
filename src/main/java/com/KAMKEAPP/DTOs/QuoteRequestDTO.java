package com.KAMKEAPP.DTOs;

import java.time.LocalDateTime;
import java.util.List;

import com.KAMKEAPP.model.WorkDetail;

public class QuoteRequestDTO {

    private Long id;
    private Long customerId;
    private Long serviceProviderId;
    private Long serviceId;

    private List<WorkDetail> workIsFor;
    private List<WorkDetail> installationWork;
    private List<WorkDetail> repairingOrMaintenanceWork;
    private List<WorkDetail> consultantRequiredFor;
    private List<WorkDetail> extraCharges;

    private Double providerQuotedPrice;
    private Double visitCharge;
    private RequestStatus status;
    private LocalDateTime createdAt;

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getServiceProviderId() { return serviceProviderId; }
    public void setServiceProviderId(Long serviceProviderId) { this.serviceProviderId = serviceProviderId; }

    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }

    public List<WorkDetail> getWorkIsFor() { return workIsFor; }
    public void setWorkIsFor(List<WorkDetail> workIsFor) { this.workIsFor = workIsFor; }

    public List<WorkDetail> getInstallationWork() { return installationWork; }
    public void setInstallationWork(List<WorkDetail> installationWork) { this.installationWork = installationWork; }

    public List<WorkDetail> getRepairingOrMaintenanceWork() { return repairingOrMaintenanceWork; }
    public void setRepairingOrMaintenanceWork(List<WorkDetail> repairingOrMaintenanceWork) { this.repairingOrMaintenanceWork = repairingOrMaintenanceWork; }

    public List<WorkDetail> getConsultantRequiredFor() { return consultantRequiredFor; }
    public void setConsultantRequiredFor(List<WorkDetail> consultantRequiredFor) { this.consultantRequiredFor = consultantRequiredFor; }

    public List<WorkDetail> getExtraCharges() {	return extraCharges;	}
	public void setExtraCharges(List<WorkDetail> extraCharges) { this.extraCharges = extraCharges;	}
	
	public Double getProviderQuotedPrice() { return providerQuotedPrice; }
    public void setProviderQuotedPrice(Double providerQuotedPrice) { this.providerQuotedPrice = providerQuotedPrice; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public Double getVisitCharge() {return visitCharge;	}
	public void setVisitCharge(Double visitCharge) {this.visitCharge = visitCharge;	}
}
