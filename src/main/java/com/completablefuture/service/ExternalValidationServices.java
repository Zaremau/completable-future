package com.completablefuture.service;

import java.math.BigDecimal;

public class ExternalValidationServices {

    public boolean isClientActive(Long clientId){
        simulateNetworkDelay(300);
        return clientId != null && clientId > 0;
    }

    public boolean isNotFraud(Long fromAccountId, Long toAccountId, BigDecimal amount){
        simulateNetworkDelay(300);
        // Условное правило: суммы больше 1 000 000 считаем подозрительными
        return amount.compareTo(new BigDecimal("1000000")) <= 0;
    }

    public boolean isWithinDailyLimit(Long fromAccountId, BigDecimal amount){
        simulateNetworkDelay(300);
        // Условный суточный лимит 500 000
        return amount.compareTo(new BigDecimal("500000")) <=0;
    }
    private void simulateNetworkDelay(long millis){
        try{
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw  new IllegalStateException("Поток был прерван", e);
        }
    }
}
