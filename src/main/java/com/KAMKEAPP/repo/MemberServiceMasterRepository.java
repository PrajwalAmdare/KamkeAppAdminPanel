package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;


import com.KAMKEAPP.model.MemberServiceMaster;

public interface MemberServiceMasterRepository extends JpaRepository<MemberServiceMaster, Long> {

	MemberServiceMaster save(MemberServiceMaster entity);


}
