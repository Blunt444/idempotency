import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
            j.del(IdempotencyStore.prefixKey + "blunt1:blunt");
            j.del(IdempotencyStore.prefixKey + "blunt2:blunt");
        }
    }

    @Test
    void freshTest() {
        ClaimResult result = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());
    }

    @Test
    void repeatedStatusTest() {
        ClaimResult result = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());

        result = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.IN_PROGRESS, result.keyStatus());
    }

    @Test
    void exactlyOneWinner() throws InterruptedException {
        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger winners = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    ClaimResult result = IdempotencyStore.claim("blunt", "123", "blunt1");
                    if (result.keyStatus() == ClaimResult.KeyStatus.FRESH) {
                        winners.getAndAdd(1);
                    }
                } finally {
                    done.countDown();
                }

                return null;
            });
        }

        start.countDown();

        assertTrue(done.await(2000, TimeUnit.MILLISECONDS), "threads didn't finish on time");
        pool.shutdownNow();

        assertEquals(1, winners.get());
    }

    @Test
    void completeTest() {
        ClaimResult result = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());

        boolean complete = IdempotencyStore.complete("blunt", "Hey", result.id(), "blunt1");
        assertTrue(complete);

        try (Jedis j = RedisClient.get()) {
            String redisKey = IdempotencyStore.prefixKey + "blunt1:blunt";
            assertEquals("COMPLETED", j.hget(redisKey, "state"));
            assertEquals("Hey", j.hget(redisKey, "result"));
            assertTrue(j.ttl(redisKey) > 10);
        }
    }

    @Test
    void ownershipTest() {
        try (Jedis j = RedisClient.get()) {

            String redisKey = IdempotencyStore.prefixKey + "blunt1:blunt";
            ClaimResult a = IdempotencyStore.claim("blunt", "123", "blunt1");
            assertEquals(ClaimResult.KeyStatus.FRESH, a.keyStatus());

            j.del(redisKey);

            ClaimResult b = IdempotencyStore.claim("blunt", "123", "blunt1");
            assertEquals(ClaimResult.KeyStatus.FRESH, b.keyStatus());

            boolean aComplete = IdempotencyStore.complete("blunt", "hi", a.id(), "blunt1");
            assertFalse(aComplete);

        }
    }

    @Test
    void stopSecondCompleteTest() {

        ClaimResult result = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());

        boolean firstComplete = IdempotencyStore.complete("blunt", "hey", result.id(), "blunt1");
        assertTrue(firstComplete);

        boolean secondComplete = IdempotencyStore.complete("blunt", "bye", result.id(), "blunt1");
        assertFalse(secondComplete);
    }

    @Test
    void releaseTest() {
        ClaimResult a = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, a.keyStatus());

        boolean fakeRelease = IdempotencyStore.release("blunt", UUID.randomUUID().toString(), "blunt1");
        assertFalse(fakeRelease);

        boolean aRelease = IdempotencyStore.release("blunt", a.id(), "blunt1");
        assertTrue(aRelease);

        ClaimResult b = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, b.keyStatus());

        boolean bComplete1 = IdempotencyStore.complete("blunt", "hey", b.id(), "blunt1");
        assertTrue(bComplete1);

        boolean bRelease = IdempotencyStore.release("blunt", b.id(), "blunt1");
        assertFalse(bRelease);

        boolean bComplete2 = IdempotencyStore.complete("blunt", "bye", b.id(), "blunt1");
        assertFalse(bComplete2);

        ClaimResult c = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals("hey", c.result());
        assertEquals(ClaimResult.KeyStatus.COMPLETED, c.keyStatus());
    }

    @Test
    void sameKeyDifferentRequestsTest() {
        ClaimResult a = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.FRESH, a.keyStatus());

        ClaimResult b = IdempotencyStore.claim("blunt", "456", "blunt1");
        assertEquals(ClaimResult.KeyStatus.MISMATCH, b.keyStatus());

        boolean aComplete = IdempotencyStore.complete("blunt", "hey", a.id(), "blunt1");
        assertTrue(aComplete);

        ClaimResult c = IdempotencyStore.claim("blunt", "123", "blunt1");
        assertEquals(ClaimResult.KeyStatus.COMPLETED, c.keyStatus());
        assertEquals("hey", c.result());

        ClaimResult d = IdempotencyStore.claim("blunt", "456", "blunt1");
        assertEquals(ClaimResult.KeyStatus.MISMATCH, d.keyStatus());
        assertEquals("", d.result());
    }

    @Test
    void sameKeyDifferentUserTest() {
        ClaimResult blunt1 = IdempotencyStore.claim("blunt", "123", "blunt1");
        ClaimResult blunt2 = IdempotencyStore.claim("blunt", "123", "blunt2");

        assertEquals(ClaimResult.KeyStatus.FRESH, blunt1.keyStatus());
        assertEquals(ClaimResult.KeyStatus.FRESH, blunt2.keyStatus());
    }
}