package com.KAMKEAPP.service;

import java.util.List;
import org.springframework.beans.BeanUtils;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.repo.SellerRepository;

import java.util.List;
import java.util.Optional;

@Service
public class SellerService {

    @Autowired
    private SellerRepository sellerRepository;

    // Register a new seller with validation
    public Seller registerSeller(Seller seller) {
        if (sellerRepository.findByEmail(seller.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use!");
        }
        if (sellerRepository.findByMobileNo(seller.getMobileNo()).isPresent()) {
            throw new RuntimeException("Mobile number already in use!");
        }
        return sellerRepository.save(seller);
    }

    // Get seller by ID
    public Optional<Seller> getSellerById(Long id) {
        return sellerRepository.findById(id);
    }

    // Get all sellers
    public List<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }

 // Update seller details
    public Seller updateSeller(Long id, Seller sellerDetails) {
        return sellerRepository.findById(id).map(existingSeller -> {
            BeanUtils.copyProperties(sellerDetails, existingSeller, "id"); // Exclude ID to avoid overwriting
            return sellerRepository.save(existingSeller);
        }).orElseThrow(() -> new RuntimeException("Seller not found with id: " + id));
    }
    
    
    // Delete seller by ID
    public void deleteSeller(Long id) {
        if (!sellerRepository.existsById(id)) {
            throw new RuntimeException("Seller not found with id: " + id);
        }
        sellerRepository.deleteById(id);
    }

	 public Optional<Seller> findById(Long id) {
	        return sellerRepository.findById(id);
	    }

	public Optional<Seller> findByUsername(String username) {
		return sellerRepository.findByUsername(username);

	}

	public void save(Seller seller) {
		// TODO Auto-generated method stub
		sellerRepository.save(seller);
	}

	public long count() {
		// TODO Auto-generated method stub
		return sellerRepository.count();
	}

	public long countByFlag(boolean b) {
		// TODO Auto-generated method stub
		return sellerRepository.countByFlag(true);
	}

}
