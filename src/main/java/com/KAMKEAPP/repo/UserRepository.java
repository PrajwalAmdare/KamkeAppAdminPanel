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

    public Optional<User> findByUsernameAndRole(String var1, Role var2);

    public Optional<User> findByMobileNoAndRole(String var1, Role var2);

    public Optional<User> deleteByUsernameAndRole(String var1, Role var2);

    public boolean existsByMobileNoAndRole(String var1, Role var2);

    public Optional<User> findByReferralCode(String var1);

    public List<User> findByRole(Role var1);
<<<<<<< HEAD

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :userId")
    public Optional<User> findByIdForUpdate(@Param("userId") Long userId);
}
=======
>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257

    public Optional<User> findByMfaChallengeHash(String challengeHash);
}
