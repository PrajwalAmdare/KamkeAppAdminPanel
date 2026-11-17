package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountRequestDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.repo.PayoutBankAccountRepository;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayoutBankAccountService {
    private static final int IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private static final int MAX_PAGE_SIZE = 100;

    private final PayoutBankAccountRepository repository;
    private final byte[] encryptionKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public PayoutBankAccountService(
            PayoutBankAccountRepository repository,
            @Value("${security.bank-details.encryption-key:}") String configuredKey) {
        this.repository = repository;
        this.encryptionKey = parseKey(configuredKey);
    }

    @Transactional(readOnly = true)
    public Optional<PayoutBankAccountResponseDTO> getForUser(Long userId) {
        return repository.findByUserId(userId).map(PayoutBankAccountResponseDTO::from);
    }

    @Transactional
    public PayoutBankAccountResponseDTO submit(Long userId, PayoutBankAccountRequestDTO request) {
        String accountNumber = request.getAccountNumber().trim();
        PayoutBankAccount account = repository.findByUserId(userId).orElseGet(PayoutBankAccount::new);
        account.setUserId(userId);
        account.setAccountHolderName(request.getAccountHolderName().trim());
        account.setBankName(request.getBankName().trim());
        account.setIfscCode(request.getIfscCode().trim().toUpperCase(java.util.Locale.ROOT));
        account.setAccountNumberEncrypted(encrypt(accountNumber));
        account.setAccountNumberLastFour(accountNumber.substring(accountNumber.length() - 4));
        account.setStatus(PayoutBankAccountStatus.PENDING);
        account.setRejectionReason(null);
        account.setSubmittedAt(LocalDateTime.now());
        account.setReviewedAt(null);
        account.setReviewedBy(null);
        account.setRazorpayFundAccountId(null);
        return PayoutBankAccountResponseDTO.from(repository.save(account));
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<PayoutBankAccountResponseDTO> getByStatus(
            PayoutBankAccountStatus status, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        Page<PayoutBankAccount> result = repository.findByStatusOrderBySubmittedAtAsc(
                status, PageRequest.of(safePage, safeSize));
        return new PageResponseDTO<>(
                result.map(PayoutBankAccountResponseDTO::from).getContent(),
                result.getTotalElements(), result.getTotalPages(), result.getNumber(), result.getSize());
    }

    @Transactional
    public PayoutBankAccountResponseDTO approve(Long accountId, String reviewer) {
        PayoutBankAccount account = findPending(accountId);
        account.setStatus(PayoutBankAccountStatus.VERIFIED);
        account.setRejectionReason(null);
        account.setReviewedAt(LocalDateTime.now());
        account.setReviewedBy(reviewer);
        account.setRazorpayFundAccountId(null);
        return PayoutBankAccountResponseDTO.from(repository.save(account));
    }

    @Transactional
    public PayoutBankAccountResponseDTO reject(Long accountId, String reviewer, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A rejection reason is required.");
        }
        PayoutBankAccount account = findPending(accountId);
        account.setStatus(PayoutBankAccountStatus.REJECTED);
        account.setRejectionReason(reason.trim());
        account.setReviewedAt(LocalDateTime.now());
        account.setReviewedBy(reviewer);
        account.setRazorpayFundAccountId(null);
        return PayoutBankAccountResponseDTO.from(repository.save(account));
    }

    @Transactional(readOnly = true)
    public PayoutBankAccount getVerifiedAccountForPayout(Long userId) {
        PayoutBankAccount account = repository.findByUserId(userId)
                .orElseThrow(() -> new PayoutException("Add payout bank details before requesting a withdrawal."));
        if (account.getStatus() != PayoutBankAccountStatus.VERIFIED) {
            throw new PayoutException("Payout bank details must be verified before requesting a withdrawal.");
        }
        return account;
    }

    public String decryptAccountNumber(PayoutBankAccount account) {
        if (encryptionKey == null) {
            throw new IllegalStateException("Bank-details encryption is not configured.");
        }
        try {
            byte[] encrypted = Base64.getDecoder().decode(account.getAccountNumberEncrypted());
            ByteBuffer buffer = ByteBuffer.wrap(encrypted);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            buffer.get(iv);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(encryptionKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException("Unable to decrypt payout bank details.", exception);
        }
    }

    @Transactional
    public void saveFundAccountId(Long bankAccountId, String fundAccountId) {
        PayoutBankAccount account = repository.findById(bankAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Payout bank account not found."));
        if (account.getStatus() != PayoutBankAccountStatus.VERIFIED) {
            throw new IllegalStateException("Payout bank details are no longer verified.");
        }
        account.setRazorpayFundAccountId(fundAccountId);
        repository.save(account);
    }

    private PayoutBankAccount findPending(Long accountId) {
        PayoutBankAccount account = repository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Payout bank account not found."));
        if (account.getStatus() != PayoutBankAccountStatus.PENDING) {
            throw new IllegalStateException("Only pending bank details can be reviewed.");
        }
        return account;
    }

    private String encrypt(String value) {
        if (encryptionKey == null) {
            throw new IllegalStateException("Bank-details encryption is not configured.");
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptionKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] ciphertext = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            ByteBuffer encrypted = ByteBuffer.allocate(iv.length + ciphertext.length);
            encrypted.put(iv);
            encrypted.put(ciphertext);
            return Base64.getEncoder().encodeToString(encrypted.array());
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to encrypt payout bank details.", exception);
        }
    }

    private static byte[] parseKey(String configuredKey) {
        if (configuredKey == null || configuredKey.trim().isEmpty()) {
            return null;
        }
        try {
            byte[] key = Base64.getDecoder().decode(configuredKey.trim());
            if (key.length != 32) {
                throw new IllegalArgumentException(
                        "BANK_DETAILS_ENCRYPTION_KEY must be a Base64-encoded 32-byte key.");
            }
            return key;
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "BANK_DETAILS_ENCRYPTION_KEY must be a Base64-encoded 32-byte key.", exception);
        }
    }
}
