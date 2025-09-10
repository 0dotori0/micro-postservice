package com.example.postservice.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static final AtomicInteger sequence = new AtomicInteger(0);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 타임스탬프 기반의 고유 ID를 생성합니다.
     * 형식: yyyyMMddHHmmss + 3자리 시퀀스 번호
     * @param prefix ID 접두사 (예: "COMP" for Company)
     * @return 생성된 고유 ID
     */
    public static String generateId(String prefix) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(formatter);
        
        int seq = sequence.getAndIncrement() % 1000;
        String sequenceStr = String.format("%03d", seq);
        
        return prefix + timestamp + sequenceStr;
    }

    /**
     * 타임스탬프 기반의 고유 ID를 생성합니다 (접두사 없음).
     * @return 생성된 고유 ID
     */
    public static String generateId() {
        return generateId("");
    }
}