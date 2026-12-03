package com.my.proj.resource;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Criterion2Test {

    @Test
    public void testGreetingResourceTestFileDeleted() {
        assertFalse(Files.exists(Paths.get("my-app/src/test/java/com/my/proj/resource/GreetingResourceTest.java")), "GreetingResourceTest.java should be deleted");
    }
}
