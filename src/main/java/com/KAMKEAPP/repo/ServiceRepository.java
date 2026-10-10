/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository
extends JpaRepository<Service, Long> {
    public List<Service> findByProviderFor(String var1);

    public Service findByServiceProviderUsername(String var1);

    public Optional<Service> findFirstByServiceProviderOrderByIdDesc(ServiceProvider var1);

    public Optional<Service> findByServiceProviderIdAndProviderFor(Long var1, String var2);

    public List<Service> findByServiceProvider_Username(String var1);

    public void deleteByServiceProviderId(Long var1);
}

