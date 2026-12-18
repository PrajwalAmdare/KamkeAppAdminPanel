/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository
extends JpaRepository<Customer, Long> {
    public Optional<Customer> findByUsername(String var1);

    public Optional<Customer> findFirstByUsernameOrderByIdDesc(String username);

    public Optional<Customer> findByMobileNo(String var1);

    public Optional<Customer> findFirstByMobileNoOrderByIdDesc(String mobileNo);

    public List<Customer> findAllByOrderByCreatedAtDesc();

    public boolean existsByMobileNo(String var1);

    public boolean existsByMobileNoAndIdNot(String var1, Long var2);
}

