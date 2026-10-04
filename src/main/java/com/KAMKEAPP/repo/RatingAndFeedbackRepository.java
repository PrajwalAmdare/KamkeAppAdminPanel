/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.RatingAndFeedback;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RatingAndFeedbackRepository
extends JpaRepository<RatingAndFeedback, Long> {
    public List<RatingAndFeedback> findByServiceProviderId(Long var1);

    public List<RatingAndFeedback> findBySellerId(Long var1);
}

