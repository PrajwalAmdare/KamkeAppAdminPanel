/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.DTOs.QuoteRequestDTO;
import com.KAMKEAPP.model.QuoteRequest;
import com.KAMKEAPP.model.WorkDetail;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class QuoteRequestMapper {
    public static QuoteRequestDTO toDTO(QuoteRequest entity) {
        if (entity == null) {
            return null;
        }
        QuoteRequestDTO dto = new QuoteRequestDTO();
        dto.setId(entity.getId());
        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
        }
        if (entity.getServiceProvider() != null) {
            dto.setServiceProviderId(entity.getServiceProvider().getId());
        }
        if (entity.getService() != null) {
            dto.setServiceId(entity.getService().getId());
        }
        dto.setWorkIsFor(QuoteRequestMapper.copyWorkDetails(entity.getWorkIsFor()));
        dto.setInstallationWork(QuoteRequestMapper.copyWorkDetails(entity.getInstallationWork()));
        dto.setRepairingOrMaintenanceWork(QuoteRequestMapper.copyWorkDetails(entity.getRepairingOrMaintenanceWork()));
        dto.setConsultantRequiredFor(QuoteRequestMapper.copyWorkDetails(entity.getConsultantRequiredFor()));
        dto.setExtraCharges(entity.getExtraCharges());
        dto.setVisitCharge(entity.getVisitCharge());
        dto.setProviderQuotedPrice(entity.getProviderQuotedPrice());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public static QuoteRequest toEntity(QuoteRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        QuoteRequest entity = new QuoteRequest();
        entity.setWorkIsFor(QuoteRequestMapper.copyWorkDetails(dto.getWorkIsFor()));
        entity.setInstallationWork(QuoteRequestMapper.copyWorkDetails(dto.getInstallationWork()));
        entity.setRepairingOrMaintenanceWork(QuoteRequestMapper.copyWorkDetails(dto.getRepairingOrMaintenanceWork()));
        entity.setConsultantRequiredFor(QuoteRequestMapper.copyWorkDetails(dto.getConsultantRequiredFor()));
        entity.setExtraCharges(dto.getExtraCharges());
        entity.setVisitCharge(dto.getVisitCharge());
        entity.setProviderQuotedPrice(dto.getProviderQuotedPrice());
        entity.setStatus(dto.getStatus());
        return entity;
    }

    private static List<WorkDetail> copyWorkDetails(List<WorkDetail> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        return source.stream().map(w -> new WorkDetail(w.getName(), w.getUnit(), w.getPrice())).collect(Collectors.toList());
    }
}

