package com.KAMKEAPP.service;

import java.util.List;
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
        if (sellerRepository.findByEmailAddress(seller.getEmailAddress()).isPresent()) {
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
        Optional<Seller> existingSeller = sellerRepository.findById(id);

        if (existingSeller.isPresent()) {
            Seller seller = existingSeller.get();
            seller.setUsername(sellerDetails.getUsername());
            seller.setMobileNo(sellerDetails.getMobileNo());
            seller.setShopName(sellerDetails.getShopName());
            seller.setGstNumber(sellerDetails.getGstNumber());
            seller.setAddress(sellerDetails.getAddress());
            seller.setProprietorName(sellerDetails.getProprietorName());
            seller.setEmailAddress(sellerDetails.getEmailAddress());
            seller.setShopOpenTime(sellerDetails.getShopOpenTime());
            seller.setSellerType(sellerDetails.getSellerType());
            seller.setSellerType(sellerDetails.getAddress());

            return sellerRepository.save(seller);
        } else {
            throw new RuntimeException("Seller not found with id: " + id);
        }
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
