package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.PushNotificationCampaign;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PushNotificationCampaignRepository extends JpaRepository<PushNotificationCampaign, Long> {

    Page<PushNotificationCampaign> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    List<PushNotificationCampaign> findByStatusAndScheduledTimeLessThanEqual(String status, LocalDateTime time);

    List<PushNotificationCampaign> findByStatus(String status);
}
