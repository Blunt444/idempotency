import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.idempotency.ClaimResult;
import com.idempotency.IdempotencyStore;

public class IdempotencyStoreTest {
    @Test
    void claimTest() {
        ClaimResult result = IdempotencyStore.claim("blunt");
        assertEquals(ClaimResult.KeyStatus.FRESH, result.keyStatus());
    }
}
