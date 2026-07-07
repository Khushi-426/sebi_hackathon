package com.platform.architecture;

import com.platform.DrhpPlatformApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Verifies the module model: no cyclic module dependencies and no access to another module's
 * internals except through its named interfaces ({@code api}, {@code events}).
 */
class ModularityTest {

    @Test
    void verifies_module_boundaries() {
        ApplicationModules.of(DrhpPlatformApplication.class).verify();
    }
}
