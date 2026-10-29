package com.KAMKEAPP.service;

import com.KAMKEAPP.model.AppSetting;
import com.KAMKEAPP.repo.AppSettingRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppSettingService {
    public static final String REFERRAL_PERCENTAGE = "referral_percentage";
    public static final String WITHDRAWAL_START_DAY = "withdrawal_start_day";
    public static final String WITHDRAWAL_END_DAY = "withdrawal_end_day";
    public static final String MIN_WITHDRAWAL_AMOUNT = "min_withdrawal_amount";
    public static final String ADMIN_REFERRAL_CODE = "admin_referral_code";

    private static final BigDecimal DEFAULT_REFERRAL_PERCENTAGE = new BigDecimal("20");
    private static final BigDecimal DEFAULT_MIN_WITHDRAWAL = new BigDecimal("100");
    private static final String DEFAULT_ADMIN_CODE = "KAMKEADMIN";

    private final AppSettingRepository settingRepository;

    public AppSettingService(AppSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public BigDecimal getDecimal(String key) {
        Optional<AppSetting> setting = settingRepository.findByKey(key);
        if (!setting.isPresent()) {
            if ("commission_percent".equals(key) || REFERRAL_PERCENTAGE.equals(key)) {
                return DEFAULT_REFERRAL_PERCENTAGE;
            }
            if ("active_membership_amount".equals(key)) {
                return new BigDecimal("150");
            }
            if ("min_withdrawal".equals(key) || MIN_WITHDRAWAL_AMOUNT.equals(key)) {
                return DEFAULT_MIN_WITHDRAWAL;
            }
            return BigDecimal.ZERO;
        }
        return new BigDecimal(setting.get().getValue());
    }

    public int getInt(String key) {
        Optional<AppSetting> setting = settingRepository.findByKey(key);
        if (!setting.isPresent()) {
            if (WITHDRAWAL_START_DAY.equals(key)) {
                return 1;
            }
            if (WITHDRAWAL_END_DAY.equals(key)) {
                return 5;
            }
            return 0;
        }
        try {
            return new BigDecimal(setting.get().getValue()).intValueExact();
        } catch (Exception e) {
            return 0;
        }
    }

    public String getString(String key, String defaultValue) {
        Optional<AppSetting> setting = settingRepository.findByKey(key);
        if (!setting.isPresent()) {
            if (ADMIN_REFERRAL_CODE.equals(key)) {
                return DEFAULT_ADMIN_CODE;
            }
            return defaultValue;
        }
        return setting.get().getValue();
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

    @Transactional
    public AppSetting setInt(String key, int value, String description) {
        return setDecimal(key, BigDecimal.valueOf(value), description);
    }

    @Transactional
    public AppSetting setString(String key, String value, String description) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Setting key is required.");
        }
        AppSetting setting = settingRepository.findByKey(key).orElseGet(AppSetting::new);
        setting.setKey(key);
        setting.setValue(value != null ? value.trim() : "");
        setting.setDescription(description);
        return settingRepository.save(setting);
    }
}
