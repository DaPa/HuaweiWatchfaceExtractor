package com.huawei.watchface.extractor;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ImageExtractorErrorTest {
    @Test
    public void missingImageMarkerIsReported() throws Exception {
        File archive = File.createTempFile("watchface", ".hwt");
        File output = new File(archive + "_extra");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("com.huawei.watchface"));
                zip.write(new byte[4096]);
                zip.closeEntry();
            }
            IOException error = assertThrows(IOException.class, () -> new ImageExtractor().read(archive, output));
            assertTrue(error.getMessage().contains("image marker not found"));
            assertTrue(!output.exists());
        } finally {
            output.delete();
            archive.delete();
        }
    }

    @Test
    public void findsImageMarkerBeyondCompressedArchiveSize() throws Exception {
        File archive = File.createTempFile("watchface", ".hwt");
        File output = new File(archive + "_extra");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("com.huawei.watchface"));
                zip.write(new byte[4096]);
                zip.write(new byte[]{85, 85, 85, 85, 0, 0, 0, 0,
                        0, 0, 0, 0, 1, 0, 1, 0, 1, 2, 3, (byte) 255});
                zip.closeEntry();
            }
            new ImageExtractor().read(archive, output);
            assertTrue(new File(output, "0.png").isFile());
        } finally {
            new File(output, "0.png").delete();
            output.delete();
            archive.delete();
        }
    }

    @Test
    public void nestedWatchfaceEntryIsExtracted() throws Exception {
        File archive = File.createTempFile("watchface", ".hwt");
        File output = new File(archive + "_extra");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("WF87v4/com.huawei.watchface"));
                zip.write(new byte[]{85, 85, 85, 85, 0, 0, 0, 0,
                        0, 0, 0, 0, 1, 0, 1, 0, 1, 2, 3, (byte) 255});
                zip.closeEntry();
            }
            new ImageExtractor().read(archive, output);
            assertTrue(new File(output, "0.png").isFile());
        } finally {
            new File(output, "0.png").delete();
            output.delete();
            archive.delete();
        }
    }

    @Test
    public void firstImageParsingFailureIsReported() throws Exception {
        File input = File.createTempFile("watchface", ".bin");
        File output = new File(input + "_extra");
        try {
            Files.write(input.toPath(), new byte[]{85, 85, 85, 85, 0, 0, 0, 0});
            IOException error = assertThrows(IOException.class, () -> new ImageExtractor().read(input, output));
            assertTrue(error.getMessage().contains("Failed to parse the first image"));
            assertTrue(error.getMessage().contains("EOFException"));
        } finally {
            output.delete();
            input.delete();
        }
    }
    @Test
    public void missingWatchfaceEntryIsReported() throws Exception {
        File archive = File.createTempFile("watchface", ".hwt");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.finish();
            }
            IOException error = assertThrows(IOException.class,
                    () -> new ImageExtractor().read(archive, new File(archive + "_extra")));
            assertTrue(error.getMessage().contains("com.huawei.watchface"));
        } finally {
            archive.delete();
        }
    }
}