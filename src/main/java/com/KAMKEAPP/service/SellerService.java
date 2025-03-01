package com.KAMKEAPP.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.repo.SellerRepository;

@Service
public class SellerService {

	@Autowired
    private SellerRepository sellerRepository;

	public void save(Seller seller) {
		// TODO Auto-generated method stub
		sellerRepository.save(seller);
	}

	public List<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }
}
