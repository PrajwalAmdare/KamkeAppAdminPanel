package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Qualification;
@Repository
public interface QualificationRepository extends JpaRepository<Qualification, Long> {

	Qualification save(Qualification entity);

}
