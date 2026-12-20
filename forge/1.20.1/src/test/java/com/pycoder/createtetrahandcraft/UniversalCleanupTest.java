package com.pycoder.createtetrahandcraft;

import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalCleanupTest {
    @Test void noRetiredHooks() throws Exception {
        var res=Path.of("src/main/resources");
        var hooks=Files.readString(res.resolve("create_tetra_handcraft.mixins.json"));
        for(String old:new String[]{"LifecycleMixin","HandSawToolActionMixin","EntityFireTracking","PlayerExhaustion"})
            assertFalse(hooks.contains(old),old);
        try(var files=Files.walk(res.resolve("data/tetra"))) {
            assertFalse(files.anyMatch(p->p.getFileName().toString().matches("s0[1-8]_.*json")));
        }
        assertFalse(Files.exists(res.resolve("defaultconfigs/create_tetra_handcraft-server.toml")));
    }
}