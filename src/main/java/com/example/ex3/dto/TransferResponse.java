package com.example.ex3.dto;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

@JsonClassDescription("Kết quả xử lý giao dịch chuyển khoản ngân hàng")
public record TransferResponse(

        @JsonPropertyDescription("Mã định danh giao dịch duy nhất từ Core Banking")
        String transactionId,

        @JsonPropertyDescription("Trạng thái giao dịch: SUCCESS hoặc FAILED")
        String status,

        @JsonPropertyDescription("Thông báo chi tiết kết quả hoặc lý do giao dịch thất bại")
        String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, "SUCCESS", message);
    }

    public static TransferResponse failed(String message) {
        return new TransferResponse(null, "FAILED", message);
    }
}
