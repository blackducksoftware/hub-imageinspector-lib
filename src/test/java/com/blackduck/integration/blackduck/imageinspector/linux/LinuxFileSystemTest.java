package com.blackduck.integration.blackduck.imageinspector.linux;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class LinuxFileSystemTest {

    @BeforeAll
    public static void setUpBeforeAll() throws Exception {
    }

    @AfterAll
    public static void tearDownAfterAll() throws Exception {
    }

    @Test
    public void testWriteToTarGz() throws IOException {
        final LinuxFileSystem fSys = new LinuxFileSystem(new File("src/test/resources/imageDir"), new FileOperations());
        final File outputTarFile = new File("test/containerFileSystem.tar.gz");
        outputTarFile.delete();
        assertFalse(outputTarFile.exists());
        fSys.writeToTarGz(outputTarFile, null);
        assertTrue(outputTarFile.exists());
        assertTrue(outputTarFile.length() > 800L);
    }

    @Test
    public void testWriteToTarGzWithExclusions() throws IOException {
        final LinuxFileSystem fSys = new LinuxFileSystem(new File("src/test/resources/imageDir"), new FileOperations());
        final File outputTarFile = new File("test/containerFileSystem.tar.gz");
        outputTarFile.delete();
        assertFalse(outputTarFile.exists());
        fSys.writeToTarGz(outputTarFile, "/ubuntu,/centos");
        assertTrue(outputTarFile.exists());
        assertExcludedFromTarGz(outputTarFile);
    }

    @Test
    public void testWriteToTarGzWithExclusionsWithTrailingSlash() throws IOException {
        final LinuxFileSystem fSys = new LinuxFileSystem(new File("src/test/resources/imageDir"), new FileOperations());
        final File outputTarFile = new File("test/containerFileSystem.tar.gz");
        outputTarFile.delete();
        assertFalse(outputTarFile.exists());
        fSys.writeToTarGz(outputTarFile, "/ubuntu/,/centos/");
        assertTrue(outputTarFile.exists());
        assertExcludedFromTarGz(outputTarFile);
    }

    // Check the archive's contents rather than its size: the compressed size varies with the
    // owner/group/mtime recorded in the tar headers, so it differs between machines.
    private void assertExcludedFromTarGz(File tarGzFile) throws IOException {
        List<String> entryNames = new ArrayList<>();
        try (TarArchiveInputStream tarIn = new TarArchiveInputStream(
            new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(tarGzFile))))) {
            TarArchiveEntry entry;
            while ((entry = tarIn.getNextTarEntry()) != null) {
                entryNames.add(entry.getName());
            }
        }
        assertTrue(entryNames.stream().anyMatch(name -> name.startsWith("imageDir/alpine")), "alpine should be included: " + entryNames);
        assertFalse(entryNames.stream().anyMatch(name -> name.startsWith("imageDir/ubuntu")), "ubuntu should be excluded: " + entryNames);
        assertFalse(entryNames.stream().anyMatch(name -> name.startsWith("imageDir/centos")), "centos should be excluded: " + entryNames);
    }
}
