package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.KAMKEAPP.DTOs.PayoutBankAccountRequestDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.repo.PayoutBankAccountRepository;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class PayoutBankAccountServiceTest {
    private static final String ENCRYPTION_KEY =
            Base64.getEncoder().encodeToString(new byte[32]);

    @Mock
    private PayoutBankAccountRepository repository;

    private PayoutBankAccountService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        service = new PayoutBankAccountService(repository, ENCRYPTION_KEY);
    }

    @Test
    void submitEncryptsAccountNumberAndReturnsOnlyLastFourDigits() {
        when(repository.findByUserId(12L)).thenReturn(Optional.empty());
        when(repository.save(any(PayoutBankAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));
        PayoutBankAccountRequestDTO request = request();

        PayoutBankAccountResponseDTO result = service.submit(12L, request);

        ArgumentCaptor<PayoutBankAccount> captor = ArgumentCaptor.forClass(PayoutBankAccount.class);
        verify(repository).save(captor.capture());
        PayoutBankAccount saved = captor.getValue();
        assertThat(saved.getAccountNumberEncrypted()).isNotEqualTo(request.getAccountNumber());
        assertThat(saved.getAccountNumberEncrypted()).doesNotContain(request.getAccountNumber());
        assertThat(saved.getAccountNumberLastFour()).isEqualTo("1234");
        assertThat(saved.getStatus()).isEqualTo(PayoutBankAccountStatus.PENDING);
        assertThat(service.decryptAccountNumber(saved)).isEqualTo(request.getAccountNumber());
        assertThat(result.getAccountNumberLastFour()).isEqualTo("1234");
    }

    @Test
    void pendingOrRejectedBankAccountsCannotBeUsedForPayouts() {
        PayoutBankAccount account = new PayoutBankAccount();
        account.setStatus(PayoutBankAccountStatus.PENDING);
        when(repository.findByUserId(12L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> service.getVerifiedAccountForPayout(12L))
                .isInstanceOf(PayoutException.class)
                .hasMessageContaining("must be verified");

        account.setStatus(PayoutBankAccountStatus.VERIFIED);
        assertThat(service.getVerifiedAccountForPayout(12L)).isSameAs(account);
    }

    @Test
    void bankAccountEncryptionRequiresAnEnvironmentKey() {
        PayoutBankAccountService unconfigured = new PayoutBankAccountService(repository, "");

        assertThatThrownBy(() -> unconfigured.submit(12L, request()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("encryption is not configured");
    }

    private PayoutBankAccountRequestDTO request() {
        PayoutBankAccountRequestDTO request = new PayoutBankAccountRequestDTO();
        request.setAccountHolderName("Payout Test User");
        request.setBankName("Example Bank");
        request.setIfscCode("HDFC0000001");
        request.setAccountNumber("12345678901234");
        return request;
    }
}
