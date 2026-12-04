package ac.oomph.boarium.boar;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

// Fails each test in which Boar reported a fault that the test did not take with TestBoar.expectFault, also when the fault came while the test cleaned up.
public final class NoFaults implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) {
        TestBoar.forgetFaults();
    }

    @Override
    public void afterEach(ExtensionContext context) {
        TestBoar.assertNoFaults();
    }
}
