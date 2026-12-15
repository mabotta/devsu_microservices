package com.devsu.accounts;

import com.intuit.karate.Runner;
import com.intuit.karate.Results;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class KarateRunner {
    @Test
    void runScenarios() {
        Results results = Runner.path("classpath:com/devsu/accounts").parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }
}
