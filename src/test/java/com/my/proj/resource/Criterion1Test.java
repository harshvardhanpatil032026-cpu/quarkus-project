package com.my.proj.resource;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Criterion1Test {

    @Test
    public void testGreetingResourceFileDeleted() {
        assertFalse(Files.exists(Paths.get("my-app/src/main/java/com/my/proj/resource/GreetingResource.java")), "GreetingResource.java should be deleted");
    }
}
