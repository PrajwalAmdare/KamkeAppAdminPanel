package com.KAMKEAPP.service;

import com.KAMKEAPP.model.AppSetting;
import com.KAMKEAPP.repo.AppSettingRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppSettingService {
    private static final String REFERRAL_PERCENTAGE = "referral_percentage";
    private static final BigDecimal DEFAULT_REFERRAL_PERCENTAGE = new BigDecimal("20");

    private final AppSettingRepository settingRepository;

    public AppSettingService(AppSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public BigDecimal getDecimal(String key) {
        Optional<AppSetting> setting = settingRepository.findByKey(key);
        if (!setting.isPresent()) {
            if (REFERRAL_PERCENTAGE.equals(key)) {
                return DEFAULT_REFERRAL_PERCENTAGE;
            }
            if ("active_membership_amount".equals(key)) {
                return new BigDecimal("150");
            }
            return BigDecimal.ZERO;
        }
        return new BigDecimal(setting.get().getValue());
    }

    public int getInt(String key) {
        Optional<AppSetting> setting = settingRepository.findByKey(key);
        if (!setting.isPresent()) {
            if ("withdrawal_start_day".equals(key)) {
                return 1;
            }
            if ("withdrawal_end_day".equals(key)) {
                return 5;
            }
            return 0;
        }
        return new BigDecimal(setting.get().getValue()).intValueExact();
    }

    @Transactional
    public AppSetting setDecimal(String key, BigDecimal value, String description) {
        if (key == null || key.trim().isEmpty() || value == null) {
            throw new IllegalArgumentException("Setting key and value are required.");
        }
        AppSetting setting = settingRepository.findByKey(key).orElseGet(AppSetting::new);
        setting.setKey(key);
        setting.setValue(value.toPlainString());
        setting.setDescription(description);
        return settingRepository.save(setting);
    }
}
