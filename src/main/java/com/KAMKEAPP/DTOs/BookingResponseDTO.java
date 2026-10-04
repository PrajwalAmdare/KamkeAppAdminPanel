/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Booking;
import com.KAMKEAPP.model.BookingStatus;
import com.KAMKEAPP.model.WorkDetail;
import java.util.List;

public class BookingResponseDTO {
    private Long bookingId;
    private String bookingCode;
    private String serviceDate;
    private String serviceTimeSlot;
    private String serviceAddress;
    private BookingStatus status;
    private String remarks;
    private double distance;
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

    public static BookingResponseDTO mapToResponseDTO(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setBookingId(booking.getId());
        dto.setBookingCode(booking.getBookingId());
        dto.setServiceDate(booking.getServiceDate());
        dto.setServiceTimeSlot(booking.getServiceTimeSlot());
        dto.setServiceAddress(booking.getServiceAddress());
        dto.setStatus(booking.getStatus());
        dto.setRemarks(booking.getRemarks());
        dto.setDistance(booking.getDistance());
        if (booking.getCustomer() != null) {
            dto.setCustomerId(booking.getCustomer().getId());
            dto.setCustomerName(booking.getCustomer().getName());
            dto.setCustomerEmail(booking.getCustomer().getEmail());
            dto.setCustomerMobileNo(booking.getCustomer().getMobileNo());
            dto.setCustomerAddress(booking.getCustomer().getAddress());
        }
        if (booking.getProvider() != null) {
            dto.setProviderId(booking.getProvider().getId());
            dto.setPropritername(booking.getProvider().getName());
            dto.setProviderName(booking.getProvider().getProviderName());
            dto.setMobileNo(booking.getProvider().getMobileNo());
            dto.setEmail(booking.getProvider().getEmail());
            dto.setAddress(booking.getProvider().getAddress());
            dto.setTypeOfProfession(booking.getProvider().getTypeOfProfession());
            dto.setModeOfService(booking.getProvider().getModeOfService());
            dto.setTeamOf(booking.getProvider().getTeamOf());
            dto.setAvailibility(booking.getProvider().getAvailibility());
        }
        if (booking.getService() != null) {
            dto.setServiceId(booking.getService().getId());
            dto.setServiceName(booking.getService().getProviderFor());
            dto.setExperiance(booking.getService().getExperiance());
            dto.setQualification(booking.getService().getQualification());
            dto.setSpRegMembership(booking.getService().getSpRegMembership());
            dto.setProviderRange(booking.getService().getProviderRange());
            dto.setServiceVisitCharge(booking.getService().getVisitCharge());
            dto.setRateList(booking.getService().getRateList());
            dto.setSkills(booking.getService().getSkills());
            dto.setExpertise(booking.getService().getExpertise());
        }
        if (booking.getQuoteRequest() != null) {
            dto.setQuotationId(booking.getQuoteRequest().getId());
            dto.setWorkIsFor(booking.getQuoteRequest().getWorkIsFor());
            dto.setInstallationWork(booking.getQuoteRequest().getInstallationWork());
            dto.setRepairingOrMaintenanceWork(booking.getQuoteRequest().getRepairingOrMaintenanceWork());
            dto.setConsultantRequiredFor(booking.getQuoteRequest().getConsultantRequiredFor());
            dto.setExtraCharges(booking.getQuoteRequest().getExtraCharges());
            dto.setProviderQuotedPrice(booking.getQuoteRequest().getProviderQuotedPrice());
            dto.setQuotationVisitChagre(booking.getQuoteRequest().getVisitCharge());
        }
        return dto;
    }

    public String getCustomerAddress() {
        return this.customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getPropritername() {
        return this.propritername;
    }

    public void setPropritername(String propritername) {
        this.propritername = propritername;
    }

    public Long getProviderId() {
        return this.providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public Long getQuotationId() {
        return this.quotationId;
    }

    public void setQuotationId(Long quotationId) {
        this.quotationId = quotationId;
    }

    public Long getBookingId() {
        return this.bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingCode() {
        return this.bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public String getServiceDate() {
        return this.serviceDate;
    }

    public void setServiceDate(String serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getServiceTimeSlot() {
        return this.serviceTimeSlot;
    }

    public void setServiceTimeSlot(String serviceTimeSlot) {
        this.serviceTimeSlot = serviceTimeSlot;
    }

    public String getServiceAddress() {
        return this.serviceAddress;
    }

    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }

    public BookingStatus getStatus() {
        return this.status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return this.remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Long getCustomerId() {
        return this.customerId;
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

    public String getExperiance() {
        return this.experiance;
    }

    public void setExperiance(String experiance) {
        this.experiance = experiance;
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

    public Double getQuotationVisitChagre() {
        return this.quotationVisitChagre;
    }

    public void setQuotationVisitChagre(Double quotationVisitChagre) {
        this.quotationVisitChagre = quotationVisitChagre;
    }

    public String getRateList() {
        return this.rateList;
    }

    public void setRateList(String rateList) {
        this.rateList = rateList;
    }

    public String getAvailibility() {
        return this.availibility;
    }

    public void setAvailibility(String availibility) {
        this.availibility = availibility;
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

    public double getDistance() {
        return this.distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
}

