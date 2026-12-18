/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.ServiceProvider;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceProviderRepository
extends JpaRepository<ServiceProvider, Long> {
    public Optional<ServiceProvider> findByUsername(String var1);

    public Optional<ServiceProvider> findFirstByUsernameOrderByIdDesc(String username);

    public Optional<ServiceProvider> findByMobileNo(String var1);

    public Optional<ServiceProvider> findFirstByMobileNoOrderByIdDesc(String mobileNo);

    public List<ServiceProvider> findByFlag(boolean var1);

    public long countByFlag(boolean var1);

    public List<ServiceProvider> findByFlagOrderByCreatedAtDesc(boolean var1);

    public List<ServiceProvider> findAllByOrderByCreatedAtDesc();

    public boolean existsByMobileNo(String var1);

    public boolean existsByMobileNoAndIdNot(String var1, Long var2);

    @Query(value="SELECT s.providerFor, COUNT(DISTINCT s.serviceProvider.id) FROM Service s WHERE s.providerFor IS NOT NULL GROUP BY s.providerFor")
    public List<Object[]> countProvidersByService();
}
