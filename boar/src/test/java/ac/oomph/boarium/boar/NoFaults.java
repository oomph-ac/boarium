package ac.oomph.boarium.boar;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

// Fails each test in which Boar reported a fault that the test did not take with TestBoar.expectFault, also when the fault came while the test cleaned up.
// The fault counts are written between the tests, so that no test's log gets the count of an earlier test's faults.
public final class NoFaults implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) {
        TestBoar.flushFaultCounts();
        TestBoar.forgetFaults();
    }

    @Override
    public void afterEach(ExtensionContext context) {
        try {
            TestBoar.assertNoFaults();
        } finally {
            TestBoar.flushFaultCounts();
        }
    }
}
