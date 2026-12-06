package com.huawei.watchface.extractor;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

public class ImageExtractorTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void standalonePayloadProducesSameImagesAsArchive() throws Exception {
        File archive = new File("src/test/resources/Unnamed.hwt");
        File payload = new File(temporaryFolder.getRoot(), "com.huawei.watchface");
        boolean found = false;
        try (ZipInputStream zip = new ZipInputStream(new FileInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (!entry.isDirectory() && (entry.getName().equals("com.huawei.watchface")
                        || entry.getName().endsWith("/com.huawei.watchface"))) {
                    Files.copy(zip, payload.toPath());
                    found = true;
                    break;
                }
            }
        }
        assertTrue("Archive must contain a watchface payload", found);
        File archiveOutput = new File(temporaryFolder.getRoot(), "archive");
        File payloadOutput = new File(temporaryFolder.getRoot(), "payload");
        new ImageExtractor().read(archive, archiveOutput);
        new ImageExtractor().read(payload, payloadOutput);
        String[] images = archiveOutput.list();
        assertNotNull(images);
        assertTrue(images.length > 0);
        String[] payloadImages = payloadOutput.list();
        assertNotNull(payloadImages);
        Arrays.sort(images);
        Arrays.sort(payloadImages);
        assertArrayEquals(images, payloadImages);
        for (String image : images) {
            assertArrayEquals(Files.readAllBytes(new File(archiveOutput, image).toPath()),
                    Files.readAllBytes(new File(payloadOutput, image).toPath()));
        }
    }

    @Test
    public void test() throws Exception {
        ImageExtractor ie = new ImageExtractor();
        ie.read(new File("src/test/resources/com.huawei.watchface.rgb"), new File("target/com.huawei.watchface.rgb_extra"));
        ie.read(new File("src/test/resources/Unnamed.hwt"), new File("target/Unnamed.hwt_extra"));
    }
}
