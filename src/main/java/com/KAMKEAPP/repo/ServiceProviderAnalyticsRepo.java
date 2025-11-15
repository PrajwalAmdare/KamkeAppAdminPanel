package com.KAMKEAPP.repo;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent.EventType;

public interface ServiceProviderAnalyticsRepo extends JpaRepository<ServiceProviderAnalyticsEvent, Long> {

	@Query("SELECT COUNT(e) FROM ServiceProviderAnalyticsEvent e WHERE e.serviceProvider.username = :username AND e.eventType = :eventType")
	Long countEventsByType(@Param("username") String username, @Param("eventType") com.KAMKEAPP.model.ServiceProviderAnalyticsEvent.EventType eventType);


}
