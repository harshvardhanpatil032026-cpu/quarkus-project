package com.my.proj.resource;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Criterion3Test {

    @Test
    public void testGreetingResourceITFileDeleted() {
        assertFalse(Files.exists(Paths.get("my-app/src/test/java/com/my/proj/resource/GreetingResourceIT.java")), "GreetingResourceIT.java should be deleted");
    }
}
