package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FileUtilsTest {

    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void testReadStringValue() throws IOException {
        String filePath = folder.newFile("info.dat").getAbsolutePath();
        Files.write(Paths.get(filePath), Collections.singletonList("data"), StandardCharsets.UTF_8);
        assertTrue(new File(filePath).exists());
        assertEquals("data", FileUtils.readStringValue(filePath));
    }

    @Test
    public void testReadStringValuePathIsDirectory() throws IOException {
        String filePath = folder.newFolder("info").getAbsolutePath();
        assertTrue(new File(filePath).exists());
        assertEquals("", FileUtils.readStringValue(filePath));
    }

    @Test
    public void testReadIntFromFileDecimal() throws IOException {
        String filePath = folder.newFile("info.dat").getAbsolutePath();
        Files.write(Paths.get(filePath), Collections.singletonList("156"), StandardCharsets.UTF_8);
        assertTrue(new File(filePath).exists());
        assertEquals(156, FileUtils.readIntFromFile(filePath, 10));
    }

    @Test
    public void testReadIntFromFileHex() throws IOException {
        String filePath = folder.newFile("info.dat").getAbsolutePath();
        Files.write(Paths.get(filePath), Collections.singletonList("0x10"), StandardCharsets.UTF_8);
        assertTrue(new File(filePath).exists());
        assertEquals(16, FileUtils.readIntFromFile(filePath, 16));
    }

    @Test
    public void testReadIntFromFileInvalidFormat() throws IOException {
        String filePath = folder.newFile("info.dat").getAbsolutePath();
        Files.write(Paths.get(filePath), Collections.singletonList("test"), StandardCharsets.UTF_8);
        assertTrue(new File(filePath).exists());
        assertEquals(-1, FileUtils.readIntFromFile(filePath, 16));
    }

    @Test
    public void testReadFileExtended() throws IOException {
        // IOException case
        assertEquals(new ArrayList<>(), FileUtils.readFile(""));

        String filePath = folder.newFile("info.dat").getAbsolutePath();
        ;
        Files.write(Paths.get(filePath), Collections.singletonList("test"), StandardCharsets.UTF_8);
        // normal case
        assertEquals(new ArrayList<>(Arrays.asList("test")), FileUtils.readFile(filePath));
    }
}
