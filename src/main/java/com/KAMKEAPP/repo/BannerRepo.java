package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Banner;

@Repository
public interface BannerRepo extends JpaRepository<Banner, Long> {

}
