package com.KAMKEAPP.model;

import java.time.LocalDateTime;
import java.util.List;
import javax.persistence.*;

import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.KAMKEAPP.DTOs.RequestStatus;

@Entity
@EntityListeners(AuditingEntityListener.class)
public class QuoteRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "service_provider_id", nullable = false)
	private ServiceProvider serviceProvider;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "service_id", nullable = false)
	private Service service;

	// ✅ Updated: each work item includes name, unit, and price
	@ElementCollection
	@CollectionTable(name = "quote_request_workisfor", joinColumns = @JoinColumn(name = "quote_request_id"))
	private List<WorkDetail> workIsFor;

	@ElementCollection
	@CollectionTable(name = "quote_request_installation", joinColumns = @JoinColumn(name = "quote_request_id"))
	private List<WorkDetail> installationWork;

	@ElementCollection
	@CollectionTable(name = "quote_request_repairing", joinColumns = @JoinColumn(name = "quote_request_id"))
	private List<WorkDetail> repairingOrMaintenanceWork;

	@ElementCollection
	@CollectionTable(name = "quote_request_consultant", joinColumns = @JoinColumn(name = "quote_request_id"))
	private List<WorkDetail> consultantRequiredFor;
	
	@ElementCollection
	@CollectionTable(name = "quote_request_extra_charges", joinColumns = @JoinColumn(name = "quote_request_id"))
	private List<WorkDetail> extraCharges;


	private Double providerQuotedPrice;
	
	private Double visitCharge;

	@Enumerated(EnumType.STRING)
	private RequestStatus status = RequestStatus.PENDING;

	@CreatedDate
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(nullable = true, updatable = true)
	private LocalDateTime updatedAt;
	
	

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	// --- Getters & Setters ---
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public ServiceProvider getServiceProvider() {
		return serviceProvider;
	}

	public void setServiceProvider(ServiceProvider serviceProvider) {
		this.serviceProvider = serviceProvider;
	}

	public Service getService() {
		return service;
	}

	public void setService(Service service) {
		this.service = service;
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

	public Double getProviderQuotedPrice() {
		return providerQuotedPrice;
	}

	public void setProviderQuotedPrice(Double providerQuotedPrice) {
		this.providerQuotedPrice = providerQuotedPrice;
	}

	public RequestStatus getStatus() {
		return status;
	}

	public void setStatus(RequestStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public List<WorkDetail> getExtraCharges() {
		return extraCharges;
	}

	public void setExtraCharges(List<WorkDetail> extraCharges) {
		this.extraCharges = extraCharges;
	}

	public Double getVisitCharge() {
		return visitCharge;
	}

	public void setVisitCharge(Double visitCharge) {
		this.visitCharge = visitCharge;
	}
	
	
}
