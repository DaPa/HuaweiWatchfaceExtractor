package com.huawei.watchface.extractor;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MainTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void pickerAcceptsStandaloneWatchface() throws Exception {
        File watchface = temporaryFolder.newFile("com.huawei.watchface");
        assertTrue(Main.isWatchfaceFile(watchface));
        assertFalse(Main.isWatchfaceFile(new File(temporaryFolder.getRoot(), "missing.watchface")));
        assertFalse(Main.isWatchfaceFile(temporaryFolder.getRoot()));
        assertFalse(Main.isWatchfaceFile(temporaryFolder.newFile("other.watchface")));
        assertTrue(Main.isWatchfaceFile(temporaryFolder.newFile("face.HWT")));
    }
    @Test
    public void pickerAcceptsOnlyExistingHwtFiles() throws Exception {
        File hwt = File.createTempFile("watchface", ".HWT");
        File other = File.createTempFile("watchface", ".txt");
        try {
            assertTrue(Main.isHwtFile(hwt));
            assertFalse(Main.isHwtFile(other));
            assertFalse(Main.isHwtFile(new File(hwt.getParentFile(), "missing.hwt")));
            assertFalse(Main.isHwtFile(hwt.getParentFile()));
            assertEquals(new File(hwt.getAbsolutePath() + "_extra"), Main.defaultOutputDir(hwt));
        } finally {
            hwt.delete();
            other.delete();
        }
    }
    @Test
    public void pickerStartsBesideExecutableRatherThanWorkingDirectory() {
        File executable = new File(new File(System.getProperty("java.io.tmpdir"), "app"), "HuaweiWatchfaceExtractor-1.0.4.exe").getAbsoluteFile();
        File fallback = new File(System.getProperty("java.io.tmpdir")).getAbsoluteFile();
        assertEquals(executable.getParentFile(), Main.pickerDirectory(executable.getPath(), fallback));
        assertEquals(fallback, Main.pickerDirectory("", fallback));
        assertEquals(fallback, Main.pickerDirectory(new File(fallback, "java.exe").getPath(), fallback));
    }

    @Test
    public void recognizesExplorerExecutable() {
        assertTrue(Main.isExecutable("C:\\Windows\\explorer.exe", "explorer.exe"));
        assertTrue(Main.isExecutable("C:/Windows/EXPLORER.EXE", "explorer.exe"));
        assertFalse(Main.isExecutable("C:\\Windows\\notexplorer.exe", "explorer.exe"));
        assertFalse(Main.isExecutable("", "explorer.exe"));
    }

    @Test
    public void pausesForDirectLaunchButNotCommandShells() {
        assertTrue(Main.shouldPause("C:\\app\\HuaweiWatchfaceExtractor-1.0.4.exe", "C:\\Windows\\explorer.exe"));
        assertTrue(Main.shouldPause("C:\\app\\HuaweiWatchfaceExtractor-1.0.4.exe", "C:\\tools\\TOTALCMD64.EXE"));
        assertFalse(Main.shouldPause("C:\\app\\HuaweiWatchfaceExtractor-1.0.4.exe", "C:\\Windows\\System32\\cmd.exe"));
        assertFalse(Main.shouldPause("C:\\app\\HuaweiWatchfaceExtractor-1.0.4.exe", "C:\\tools\\pwsh.exe"));
        assertFalse(Main.shouldPause("C:\\java\\java.exe", "C:\\Windows\\explorer.exe"));
    }

    @Test
    public void desktopLaunchesShowErrorsEvenWithInputArguments() {
        assertTrue(Main.showErrorDialog(true, false));
        assertFalse(Main.showErrorDialog(false, false));
        assertFalse(Main.showErrorDialog(true, true));
    }
}