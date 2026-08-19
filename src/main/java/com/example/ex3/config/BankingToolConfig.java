package com.example.ex3.config;

import com.example.ex3.dto.TransferRequest;
import com.example.ex3.dto.TransferResponse;
import com.example.ex3.service.BankingTransferService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class BankingToolConfig {

    @Bean("bankTransferTool")
    @Description("Công cụ thực hiện giao dịch chuyển khoản ngân hàng RikkeiPay Core Banking. " +
            "Kiểm tra số dư tài khoản người gửi, thực hiện chuyển tiền đến số tài khoản người nhận tại ngân hàng chỉ định, " +
            "và trả về mã giao dịch (transactionId) cùng trạng thái SUCCESS hoặc FAILED.")
    public Function<TransferRequest, TransferResponse> bankTransferTool(BankingTransferService bankingTransferService) {
        return bankingTransferService;
    }
}
