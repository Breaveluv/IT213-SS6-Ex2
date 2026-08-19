package com.example.ex3.dto;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@JsonClassDescription("Yêu cầu thực hiện giao dịch chuyển khoản ngân hàng RikkeiPay")
public record TransferRequest(

        @JsonPropertyDescription("ID tài khoản nguồn của người dùng đang đăng nhập")
        @NotBlank(message = "ID tài khoản nguồn không được để trống")
        String senderAccountId,

        @JsonPropertyDescription("Số tài khoản của người nhận tiền")
        @NotBlank(message = "Số tài khoản người nhận không được để trống")
        String receiverAccountNumber,

        @JsonPropertyDescription("Mã ngân hàng nhận (VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB)")
        @NotBlank(message = "Mã ngân hàng nhận không được để trống")
        @Pattern(
                regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB)$",
                message = "Mã ngân hàng nhận không hợp lệ"
        )
        String bankCode,

        @JsonPropertyDescription("Số tiền chuyển khoản (VND), tối thiểu 10,000 VND")
        @NotNull(message = "Số tiền chuyển khoản không được để trống")
        @DecimalMin(value = "10000", message = "Số tiền chuyển khoản tối thiểu phải từ 10,000 VND")
        BigDecimal amount,

        @JsonPropertyDescription("Nội dung chuyển khoản")
        @Size(max = 255, message = "Nội dung chuyển khoản không được vượt quá 255 ký tự")
        String description
) {
}
