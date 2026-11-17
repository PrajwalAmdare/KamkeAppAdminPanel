package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ProviderAutoActivationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProviderAutoActivationRunner.class);

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<ServiceProvider> unverifiedSPs = this.serviceProviderRepository.findByFlag(false);
            if (!unverifiedSPs.isEmpty()) {
                log.info("Auto-activating {} unverified service providers in database...", unverifiedSPs.size());
                for (ServiceProvider sp : unverifiedSPs) {
                    sp.setFlag(true);
                }
                this.serviceProviderRepository.saveAll(unverifiedSPs);
                log.info("Auto-activated all unverified service providers successfully.");
            }

            List<Seller> unverifiedSellers = this.sellerRepository.findByFlag(false);
            if (!unverifiedSellers.isEmpty()) {
                log.info("Auto-activating {} unverified sellers in database...", unverifiedSellers.size());
                for (Seller s : unverifiedSellers) {
                    s.setFlag(true);
                }
                this.sellerRepository.saveAll(unverifiedSellers);
                log.info("Auto-activated all unverified sellers successfully.");
            }

            List<Manufacturer> unverifiedM = this.manufacturerRepository.findByFlag(false);
            if (!unverifiedM.isEmpty()) {
                log.info("Auto-activating {} unverified manufacturers in database...", unverifiedM.size());
                for (Manufacturer m : unverifiedM) {
                    m.setFlag(true);
                }
                this.manufacturerRepository.saveAll(unverifiedM);
                log.info("Auto-activated all unverified manufacturers successfully.");
            }
        } catch (Exception e) {
            log.warn("Auto-activation runner encountered non-fatal error: {}", e.getMessage());
        }
    }
}
