package com.example.ex3.service;

import com.example.ex3.dto.TransferRequest;
import com.example.ex3.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BankingTransferService implements Function<TransferRequest, TransferResponse> {

    private static final Logger log = LoggerFactory.getLogger(BankingTransferService.class);
    private final Validator validator;
    private final ConcurrentHashMap<String, BigDecimal> accountBalances = new ConcurrentHashMap<>();
    private static final BigDecimal DEFAULT_INITIAL_BALANCE = new BigDecimal("50000000");

    public BankingTransferService(Validator validator) {
        this.validator = validator;
    }

    public BigDecimal getBalance(String accountId) {
        return accountBalances.computeIfAbsent(accountId, k -> DEFAULT_INITIAL_BALANCE);
    }

    public void setBalance(String accountId, BigDecimal balance) {
        accountBalances.put(accountId, balance);
    }

    @Override
    public TransferResponse apply(TransferRequest request) {
        log.info("========== [CORE BANKING] BẮT ĐẦU XỬ LÝ GIAO DỊCH CHUYỂN KHOẢN ==========");
        log.info("Tham số đầu vào: {}", request);

        if (validator != null) {
            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                String errorMsg = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining("; "));
                log.warn("❌ [VALIDATION ERROR] Dữ liệu giao dịch không hợp lệ: {}", errorMsg);
                return TransferResponse.failed("Dữ liệu không hợp lệ: " + errorMsg);
            }
        }

        String senderId = request.senderAccountId();
        BigDecimal transferAmount = request.amount();
        BigDecimal currentBalance = getBalance(senderId);

        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.of("vi", "VN"));
        String formattedAmount = currencyFormatter.format(transferAmount);
        String formattedBalanceBefore = currencyFormatter.format(currentBalance);

        log.info("Số dư hiện tại của tài khoản {}: {}", senderId, formattedBalanceBefore);
        log.info("Số tiền yêu cầu chuyển: {}", formattedAmount);

        if (currentBalance.compareTo(transferAmount) < 0) {
            String failMsg = String.format(
                    "Giao dịch thất bại: Số dư tài khoản không đủ. Số dư khả dụng: %s, số tiền cần chuyển: %s",
                    formattedBalanceBefore, formattedAmount
            );
            log.warn("❌ [INSUFFICIENT FUNDS] {}", failMsg);
            return TransferResponse.failed(failMsg);
        }

        BigDecimal newBalance = currentBalance.subtract(transferAmount);
        accountBalances.put(senderId, newBalance);
        String formattedBalanceAfter = currencyFormatter.format(newBalance);

        String transactionId = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();

        String successMsg = String.format(
                "Chuyển khoản thành công %s từ tài khoản %s đến số tài khoản %s tại ngân hàng %s. Nội dung: '%s'. Số dư còn lại: %s",
                formattedAmount, senderId, request.receiverAccountNumber(), request.bankCode(),
                (request.description() != null ? request.description() : "Chuyen tien"),
                formattedBalanceAfter
        );

        log.info("✅ [TRANSACTION SUCCESS] Mã GD: {}, Chi tiết: {}", transactionId, successMsg);
        log.info("=========================================================================");

        return TransferResponse.success(transactionId, successMsg);
    }
}
