/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.ServiceProviderStatsDTO;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceProviderService {
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private ServiceProviderAnalyticsRepo serviceProviderAnalyticsEventRepository;

    public void save(ServiceProvider serviceProvider) {
        this.serviceProviderRepository.save(serviceProvider);
    }

    public List<ServiceProvider> getAllServiceProviders() {
        return this.serviceProviderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<ServiceProvider> findByFlagOrderByCreatedAtDesc(boolean flag) {
        return this.serviceProviderRepository.findByFlagOrderByCreatedAtDesc(flag);
    }

    public Optional<ServiceProvider> findById(Long id) {
        return this.serviceProviderRepository.findById(id);
    }

    public Optional<ServiceProvider> findByUsername(String username) {
        Optional<ServiceProvider> first = this.serviceProviderRepository.findFirstByUsernameOrderByIdDesc(username);
        return first.isPresent() ? first : this.serviceProviderRepository.findByUsername(username);
    }

    public long count() {
        return this.serviceProviderRepository.count();
    }

    public long countByFlag(boolean b) {
        return this.serviceProviderRepository.countByFlag(true);
    }

    public void deleteServiceProvider(Long id) {
        if (!this.serviceProviderRepository.existsById(id)) {
            throw new RuntimeException("Provider not found with id: " + id);
        }
        this.serviceProviderRepository.deleteById(id);
    }

    public ServiceProviderStatsDTO getStatsForProvider(String username) {
        long callsCount = this.serviceProviderAnalyticsEventRepository.countEventsByType(username,
                ServiceProviderAnalyticsEvent.EventType.CALL_RECEIVED);
        long searchCount = this.serviceProviderAnalyticsEventRepository.countEventsByType(username,
                ServiceProviderAnalyticsEvent.EventType.SEARCH);
        long viewCount = this.serviceProviderAnalyticsEventRepository.countEventsByType(username,
                ServiceProviderAnalyticsEvent.EventType.VIEW);
        return new ServiceProviderStatsDTO(searchCount, viewCount, callsCount);
    }

    public void createAnalyticsEvent(String serviceProviderUsername, String eventType) {
        ServiceProvider provider = findByUsername(serviceProviderUsername)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
        ServiceProviderAnalyticsEvent event = new ServiceProviderAnalyticsEvent();
        event.setServiceProvider(provider);
        event.setEventType(ServiceProviderAnalyticsEvent.EventType.valueOf(eventType));
        event.setTimestamp(LocalDateTime.now());
        this.serviceProviderAnalyticsEventRepository.save(event);
    }
}
