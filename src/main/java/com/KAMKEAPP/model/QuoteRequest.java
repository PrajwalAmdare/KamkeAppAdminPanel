/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.CascadeType
 *  javax.persistence.CollectionTable
 *  javax.persistence.Column
 *  javax.persistence.ElementCollection
 *  javax.persistence.Entity
 *  javax.persistence.EntityListeners
 *  javax.persistence.EnumType
 *  javax.persistence.Enumerated
 *  javax.persistence.FetchType
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 *  org.hibernate.annotations.Cascade
 *  org.hibernate.annotations.CascadeType
 *  org.hibernate.annotations.UpdateTimestamp
 *  org.springframework.data.annotation.CreatedDate
 *  org.springframework.data.jpa.domain.support.AuditingEntityListener
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.WorkDetail;
import java.time.LocalDateTime;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(value={AuditingEntityListener.class})
public class QuoteRequest {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="customer_id", nullable=false)
    private Customer customer;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="service_provider_id")
    private ServiceProvider serviceProvider;
    @ManyToOne(fetch=FetchType.LAZY, cascade={CascadeType.ALL})
    @JoinColumn(name="service_id")
    private Service service;
    @ElementCollection
    @CollectionTable(name="quote_request_workisfor", joinColumns={@JoinColumn(name="quote_request_id")})
    @Cascade(value={org.hibernate.annotations.CascadeType.ALL})
    private List<WorkDetail> workIsFor;
    @ElementCollection
    @CollectionTable(name="quote_request_installation", joinColumns={@JoinColumn(name="quote_request_id")})
    @Cascade(value={org.hibernate.annotations.CascadeType.ALL})
    private List<WorkDetail> installationWork;
    @ElementCollection
    @CollectionTable(name="quote_request_repairing", joinColumns={@JoinColumn(name="quote_request_id")})
    @Cascade(value={org.hibernate.annotations.CascadeType.ALL})
    private List<WorkDetail> repairingOrMaintenanceWork;
    @ElementCollection
    @CollectionTable(name="quote_request_consultant", joinColumns={@JoinColumn(name="quote_request_id")})
    @Cascade(value={org.hibernate.annotations.CascadeType.ALL})
    private List<WorkDetail> consultantRequiredFor;
    @ElementCollection
    @CollectionTable(name="quote_request_extra_charges", joinColumns={@JoinColumn(name="quote_request_id")})
    @Cascade(value={org.hibernate.annotations.CascadeType.ALL})
    private List<WorkDetail> extraCharges;
    private Double providerQuotedPrice;
    private Double visitCharge;
    @Enumerated(value=EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;
    @CreatedDate
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable=true, updatable=true)
    private LocalDateTime updatedAt;

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public ServiceProvider getServiceProvider() {
        return this.serviceProvider;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public Service getService() {
        return this.service;
    }

    public void setService(Service service) {
        this.service = service;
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

    public Double getProviderQuotedPrice() {
        return this.providerQuotedPrice;
    }

    public void setProviderQuotedPrice(Double providerQuotedPrice) {
        this.providerQuotedPrice = providerQuotedPrice;
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<WorkDetail> getExtraCharges() {
        return this.extraCharges;
    }

    public void setExtraCharges(List<WorkDetail> extraCharges) {
        this.extraCharges = extraCharges;
    }

    public Double getVisitCharge() {
        return this.visitCharge;
    }

    public void setVisitCharge(Double visitCharge) {
        this.visitCharge = visitCharge;
    }
}

