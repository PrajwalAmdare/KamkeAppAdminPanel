package com.KAMKEAPP.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.MembershipPlan;
@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
	List<MembershipPlan> findByPlanFor(String planFor);

	Optional<MembershipPlan> findByPlanName(String string);

	Optional<MembershipPlan> findByPlanNameAndPlanFor(String string, String name);
}
