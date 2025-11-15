package com.KAMKEAPP.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.User;

import java.util.List;
import java.util.Optional;
@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByUsername(String username);

	Optional<Seller> findByMobileNo(String mobileNumber);

	 long countByFlag(boolean flag);

	Optional<Seller> findByEmail(String email);

	List<Seller> findByFlag(boolean flag);

	List<Seller> findByFlagOrderByCreatedAtDesc(boolean flag);

	List<Seller> findAllByOrderByCreatedAtDesc();

	boolean existsByMobileNo(String mobileNo);

	boolean existsByMobileNoAndIdNot(String newMobileNo, Long sellerId);

	@Query("SELECT s.address, COUNT(DISTINCT s.id) AS sellerCount " +
		       "FROM Seller s " +
		       "JOIN s.products sp " +
		       "WHERE sp.modelNumber IN (" +
		       "  SELECT pit.modelNumber FROM ProductInfoTemplate pit WHERE pit.username = :manufacturerUsername" +
		       ") " +
		       "GROUP BY s.address " +
		       "ORDER BY sellerCount ASC")
		List<Object[]> findAreasWithSellerCountForManufacturer(@Param("manufacturerUsername") String manufacturerUsername);

}
