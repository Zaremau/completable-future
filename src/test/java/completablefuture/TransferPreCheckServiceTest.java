package completablefuture;

import com.completablefuture.model.PreCheckResult;
import com.completablefuture.model.TransferRequest;
import com.completablefuture.service.ExternalValidationServices;
import com.completablefuture.service.TransferPreCheckService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TransferPreCheckServiceTest {

    private static final ExecutorService EXECUTOR_SERVICE = Executors.newFixedThreadPool(3);
    private static final TransferPreCheckService preCheckService = new TransferPreCheckService(new ExternalValidationServices(), EXECUTOR_SERVICE);


    @AfterAll
    static void tearDown(){
        EXECUTOR_SERVICE.shutdown();
    }

    @Test
    @DisplayName("Сравнение времени вызова параллельного метода через CompletableFuture и последовтельного метода")
    void compareSequentialAndParallelExecution(){
        TransferRequest request  = new TransferRequest(1L, 100L, 240L, new BigDecimal("2500"));

        //Запуск последовательного метода
        PreCheckResult sequentialResult = preCheckService.checkSequential(request);

        //Запуск параллельного метода
        PreCheckResult parallelResult = preCheckService.checkParallel(request);

        System.out.println("=== РЕЗУЛЬТАТЫ ЗАМЕРА ВРЕМЕНИ ===");
        System.out.printf("Последовательно (3 вызова по 300 мс): %d мс | Approved: %s%n",
                sequentialResult.elapsedTimeMs(), sequentialResult.isApproved());

        System.out.printf("Параллельно (CompletableFuture.allOf): %d мс | Approved: %s%n",
                parallelResult.elapsedTimeMs(), parallelResult.isApproved());

        assertTrue(sequentialResult.isApproved());
        assertTrue(parallelResult.isApproved());
        assertTrue(parallelResult.elapsedTimeMs() < sequentialResult.elapsedTimeMs() / 2,
                "Параллельное выполнение должно быть минимум в 2 раза быстрее последовательного");
    }
}
