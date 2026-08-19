package com.example.ex3.runner;

import com.example.ex3.dto.TransferRequest;
import com.example.ex3.dto.TransferResponse;
import com.example.ex3.service.BankingTransferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.function.Function;

@Component
public class BankingToolDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BankingToolDemoRunner.class);

    private final ApplicationContext applicationContext;
    private final Function<TransferRequest, TransferResponse> bankTransferTool;
    private final BankingTransferService bankingTransferService;

    public BankingToolDemoRunner(
            ApplicationContext applicationContext,
            @Qualifier("bankTransferTool") Function<TransferRequest, TransferResponse> bankTransferTool,
            BankingTransferService bankingTransferService) {
        this.applicationContext = applicationContext;
        this.bankTransferTool = bankTransferTool;
        this.bankingTransferService = bankingTransferService;
    }

    @Override
    public void run(String... args) {
        log.info("");
        log.info("=========================================================================================");
        log.info("  🚀 RIKKEI INTELLIGENT BANKING SUITE (RikkeiPay) - BÀI 2: SPRING AI TOOL DEMO");
        log.info("=========================================================================================");

        log.info(">>> [BƯỚC 1] KIỂM TRA ĐĂNG KÝ BEAN FUNCTION 'bankTransferTool' TRONG SPRING CONTEXT <<<");
        boolean containsBean = applicationContext.containsBean("bankTransferTool");
        log.info("✅ Bean 'bankTransferTool' tồn tại trong Spring Context: {}", containsBean);

        if (containsBean) {
            Object beanInstance = applicationContext.getBean("bankTransferTool");
            log.info("✅ Bean Class Type: {}", beanInstance.getClass().getName());
            log.info("✅ Implements java.util.function.Function: {}", (beanInstance instanceof Function));

            try {
                Method beanMethod = com.example.ex3.config.BankingToolConfig.class.getMethod("bankTransferTool", BankingTransferService.class);
                if (beanMethod.isAnnotationPresent(Description.class)) {
                    Description desc = beanMethod.getAnnotation(Description.class);
                    log.info("✅ Metadata @Description (cho LLM Tool Calling): \"{}\"", desc.value());
                }
            } catch (NoSuchMethodException e) {
                log.warn("Không tìm thấy method cấu hình bean: {}", e.getMessage());
            }
        }
        log.info("-----------------------------------------------------------------------------------------");

        log.info(">>> [BƯỚC 2] THỰC THI GIAO DỊCH HỢP LỆ & ĐỦ SỐ DƯ (SUCCESS) <<<");
        TransferRequest validRequest = new TransferRequest(
                "ACC1001",
                "0987654321",
                "VCB",
                new BigDecimal("5000000"),
                "Thanh toan tien thue nha thang 8"
        );
        TransferResponse response1 = bankTransferTool.apply(validRequest);
        log.info("Kết quả trả về: Status={}, TransactionId={}, Message={}",
                response1.status(), response1.transactionId(), response1.message());
        log.info("-----------------------------------------------------------------------------------------");

        log.info(">>> [BƯỚC 3] THỰC THI GIAO DỊCH VƯỢT QUÁ SỐ DƯ KHẢ DỤNG (FAILED) <<<");
        TransferRequest overDraftRequest = new TransferRequest(
                "ACC1001",
                "0123456789",
                "MB",
                new BigDecimal("100000000"),
                "Mua oto VinFast"
        );
        TransferResponse response2 = bankTransferTool.apply(overDraftRequest);
        log.info("Kết quả trả về: Status={}, Message={}", response2.status(), response2.message());
        log.info("-----------------------------------------------------------------------------------------");

        log.info(">>> [BƯỚC 4] THỰC THI GIAO DỊCH VI PHẠM RÀNG BUỘC DỮ LIỆU (VALIDATION ERROR) <<<");
        TransferRequest invalidRequest = new TransferRequest(
                "ACC1001",
                "",
                "XYZ_UNKNOWN",
                new BigDecimal("5000"),
                "Chuyen tien test loi"
        );
        TransferResponse response3 = bankTransferTool.apply(invalidRequest);
        log.info("Kết quả trả về: Status={}, Message={}", response3.status(), response3.message());
        log.info("=========================================================================================");
        log.info("  ✨ HOÀN TẤT DEMO BÀI 2 - SPRING AI TOOL ĐƯỢC ĐĂNG KÝ VÀ HOẠT ĐỘNG CHUẨN XÁC!");
        log.info("=========================================================================================\n");
    }
}
