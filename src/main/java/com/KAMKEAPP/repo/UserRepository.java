/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.KAMKEAPP.repo;

import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import javax.persistence.LockModeType;

@Repository
public interface UserRepository
extends JpaRepository<User, Long> {
    public Optional<User> findByUsername(String var1);

    public Optional<User> findByMobileNo(String var1);

    public List<User> findAllByUsername(String username);

    public List<User> findAllByMobileNo(String mobileNo);

    public Optional<User> findFirstByUsernameOrderByIdDesc(String username);

    public Optional<User> findFirstByMobileNoOrderByIdDesc(String mobileNo);

    public Optional<User> findFirstByUsernameAndRoleOrderByIdDesc(String username, Role role);

    public Optional<User> findFirstByMobileNoAndRoleOrderByIdDesc(String mobileNo, Role role);

    public Optional<User> findByUsernameAndRole(String var1, Role var2);

    public Optional<User> findByMobileNoAndRole(String var1, Role var2);

    public Optional<User> deleteByUsernameAndRole(String var1, Role var2);

    public boolean existsByMobileNoAndRole(String var1, Role var2);

    public Optional<User> findByReferralCode(String var1);

    public List<User> findByReferredByCode(String referredByCode);

    public List<User> findByReferredByUserId(Long referredByUserId);

    public List<User> findByRole(Role var1);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :userId")
    public Optional<User> findByIdForUpdate(@Param("userId") Long userId);

    public Optional<User> findByMfaChallengeHash(String challengeHash);
}
