import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.idempotency.ClaimResult;
import com.idempotency.IdempotencyStore;
import com.idempotency.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class IdempotencyStoreTest {

    @BeforeEach
    void clear() {
        try (Jedis j = RedisClient.get()) {
            j.del(IdempotencyStore.prefixKey + "blunt");
        }
    }

    @Test
    void freshTest() {
        ClaimResult result = IdempotencyStore.claim("blunt");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());
    }

    @Test
    void repeatedStatusTest() {
        ClaimResult result = IdempotencyStore.claim("blunt");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());

        result = IdempotencyStore.claim("blunt");
        assertEquals(ClaimResult.KeyStatus.REPEATED, result.keyStatus());
    }

    @Test
    void exactlyOneWinner() throws InterruptedException{
        CountDownLatch latch = new CountDownLatch(100);
        List<ClaimResult> results = new ArrayList<>();

        for(int i = 0; i < 100;i++){
            results.add(IdempotencyStore.claim("blunt"));
            latch.countDown();
        }

        if(latch.await(1000, TimeUnit.MILLISECONDS)){
        }

        int winnerCount = 0;

        for(int i = 0; i < 100; i++){
            if(results.get(0).keyStatus() == ClaimResult.KeyStatus.FRESH){
                winnerCount++;
            }
        }

        assertEquals(1, winnerCount);
    }
}
