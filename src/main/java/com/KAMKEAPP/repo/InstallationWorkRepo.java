/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.InstallationWork;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InstallationWorkRepo
extends JpaRepository<InstallationWork, Long> {
    public List<InstallationWork> findByProviderFor(String var1);
}

