package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.model.Qualification;

public interface QualificationRepository extends JpaRepository<Qualification, Long> {

	Qualification save(Qualification entity);

}
