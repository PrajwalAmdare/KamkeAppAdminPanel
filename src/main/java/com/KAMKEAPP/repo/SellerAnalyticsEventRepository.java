package com.KAMKEAPP.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerAnalyticsEvent;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent;
import com.KAMKEAPP.model.ServiceProviderAnalyticsEvent.EventType;
public interface SellerAnalyticsEventRepository extends JpaRepository<SellerAnalyticsEvent, Long> {

    long countBySellerAndEventTypeAndTimestampBetween(
        Seller seller, SellerAnalyticsEvent.EventType eventType, LocalDateTime start, LocalDateTime end
    );

    long countBySellerAndEventType(
        Seller seller, SellerAnalyticsEvent.EventType eventType
    );

    // Query for top viewed products (product, count) in a period
    @Query("SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e " +
            "WHERE e.seller = :seller AND e.eventType = :eventType AND e.timestamp BETWEEN :start AND :end " +
            "GROUP BY e.product ORDER BY cnt DESC")
     List<Object[]> findTopProductsByViews(
             @Param("seller") Seller seller,
             @Param("eventType") SellerAnalyticsEvent.EventType eventType,
             @Param("start") LocalDateTime start,
             @Param("end") LocalDateTime end
     );

     @Query("SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e " +
    	       "WHERE e.seller = :seller AND e.eventType = :eventType " +
    	       "GROUP BY e.product ORDER BY cnt DESC")
    	List<Object[]> findTopSearchedProduct(@Param("seller") Seller seller,
    	                                      @Param("eventType") SellerAnalyticsEvent.EventType eventType);

    	@Query("SELECT COUNT(DISTINCT e.customerId) FROM SellerAnalyticsEvent e " +
    		       "WHERE e.seller = :seller AND e.eventType = :eventType")
    		long countDistinctProfileViewers(@Param("seller") Seller seller,
    		                                 @Param("eventType") SellerAnalyticsEvent.EventType eventType);
    		// Use eventType = PROFILE_VIEW

    	@Query("SELECT e.product, COUNT(e) as cnt FROM SellerAnalyticsEvent e " +
    		       "WHERE e.seller.id = :sellerId AND e.eventType = :eventType " +
    		       "GROUP BY e.product ORDER BY cnt DESC")
    		List<Object[]> findTopSearchedProducts(@Param("sellerId") Long sellerId,
    		                                       @Param("eventType") SellerAnalyticsEvent.EventType eventType);

    		@Query("SELECT COUNT(DISTINCT e.customerId) FROM SellerAnalyticsEvent e " +
    			       "WHERE e.seller.id = :sellerId AND e.eventType = :eventType")
    			long countDistinctProfileViewers(@Param("sellerId") Long sellerId,
    			                                @Param("eventType") SellerAnalyticsEvent.EventType eventType);





}
