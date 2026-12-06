package com.huawei.watchface.extractor;

import java.io.File;
import java.awt.GraphicsEnvironment;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileFilter;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Extract images from *.hwt or com.huawei.watchface file
 */
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public Main() {
    }

    public static void main(String[] args) {
        File inputFile = null;
        File outputDir = null;
        boolean interactive = showErrorDialog(launchedDirectly(), GraphicsEnvironment.isHeadless());

        if (args.length == 0) {
            if (interactive) {
                hidePrivateConsole();
                try {
                    inputFile = chooseInputFile();
                } catch (Exception e) {
                    log.error("Failed to open file picker", e);
                    JOptionPane.showMessageDialog(null, "Failed to open file picker: " + e,
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (inputFile == null) {
                    return;
                }
                outputDir = defaultOutputDir(inputFile);
            } else {
                showHelp();
                return;
            }
        } else {
            String input = args[0];
            if ("-?".equals(input) || "/?".equals(input)) {
                showHelp();
                return;
            } else {
                inputFile = new File(input);
                outputDir = defaultOutputDir(inputFile);

                if (args.length > 1) {
                    outputDir = new File(args[1]);
                }
            }
        }
        try {
            new ImageExtractor().read(inputFile, outputDir);
        } catch (Exception e) {
            log.error("Failed to extract images", e);
            if (interactive) {
                JOptionPane.showMessageDialog(null, "Failed to extract images: " + e,
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(-1);
        }
        System.exit(0);
    }

    static File defaultOutputDir(File inputFile) {
        return new File(inputFile.getAbsolutePath() + "_extra");
    }

    static boolean showErrorDialog(boolean directlyLaunched, boolean headless) {
        return directlyLaunched && !headless;
    }

    static boolean isHwtFile(File file) {
        return file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".hwt");
    }

    static boolean isWatchfaceFile(File file) {
        return isHwtFile(file) || (file.isFile() && file.getName().equals("com.huawei.watchface"));
    }

    private interface Kernel32 extends StdCallLibrary {
        Pointer GetConsoleWindow();
        int GetConsoleProcessList(int[] processes, int count);
    }

    private interface User32 extends StdCallLibrary {
        boolean ShowWindow(Pointer window, int command);
    }

    private static void hidePrivateConsole() {
        if (!System.getProperty("os.name").startsWith("Windows")) {
            return;
        }
        try {
            Kernel32 kernel = Native.load("kernel32", Kernel32.class);
            int[] processes = new int[3];
            Pointer window = kernel.GetConsoleWindow();
            if (window != null && kernel.GetConsoleProcessList(processes, processes.length) == 2) {
                Native.load("user32", User32.class).ShowWindow(window, 0);
            }
        } catch (LinkageError | RuntimeException e) {
            log.warn("Could not hide console window", e);
        }
    }

    private static File chooseInputFile() throws Exception {
        AtomicReference<File> selected = new AtomicReference<>();
        String wrapper = ProcessHandle.current().parent()
                .flatMap(process -> process.info().command()).orElse("");
        File directory = pickerDirectory(wrapper, new File(System.getProperty("user.dir")));
        SwingUtilities.invokeAndWait(() -> {
            JFileChooser chooser = new JFileChooser(directory);
            chooser.setDialogTitle("Select a watchface file");
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.setFileFilter(new FileFilter() {
                @Override
                public boolean accept(File file) {
                    return file.isDirectory() || isWatchfaceFile(file);
                }

                @Override
                public String getDescription() {
                    return "Watchface files (*.hwt, com.huawei.watchface)";
                }
            });
            while (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (file != null && isWatchfaceFile(file)) {
                    selected.set(file);
                    break;
                }
                JOptionPane.showMessageDialog(null, "Select an existing .hwt or com.huawei.watchface file.",
                        "Invalid file", JOptionPane.ERROR_MESSAGE);
            }
        });
        return selected.get();
    }

    static File pickerDirectory(String wrapper, File fallback) {
        if (!isWrapper(wrapper)) {
            return fallback;
        }
        File parent = new File(wrapper).getAbsoluteFile().getParentFile();
        return parent != null ? parent : fallback;
    }

    private static boolean launchedDirectly() {
        return ProcessHandle.current().parent()
                .map(wrapper -> shouldPause(wrapper.info().command().orElse(""),
                        wrapper.parent().flatMap(process -> process.info().command()).orElse("")))
                .orElse(false);
    }

    static boolean shouldPause(String wrapper, String launcher) {
        return isWrapper(wrapper)
                && !launcher.isEmpty()
                && !isExecutable(launcher, "cmd.exe")
                && !isExecutable(launcher, "powershell.exe")
                && !isExecutable(launcher, "pwsh.exe")
                && !isExecutable(launcher, "bash.exe")
                && !isExecutable(launcher, "sh.exe");
    }

    private static boolean isWrapper(String wrapper) {
        int separator = Math.max(wrapper.lastIndexOf('\\'), wrapper.lastIndexOf('/'));
        String executable = wrapper.substring(separator + 1).toLowerCase(java.util.Locale.ROOT);
        return executable.startsWith("huawei" + "watchface" + "extractor") && executable.endsWith(".exe");
    }

    static boolean isExecutable(String path, String name) {
        int separator = Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/'));
        return path.substring(separator + 1).equalsIgnoreCase(name);
    }

    private static void showHelp() {
        String argFormat="%1$-10s";
        System.out.print("Extract images from HWT or com.huawei.watchface file\n" +
                "Simply drag & drop a file on executable\n\n" +
                "Usage: HuaweiWatchFaceExtractor input [outputDir]\n" +
                "\t"+String.format(argFormat,"input")+"*.hwt or com.huawei.watchface file\n" +
                "\t"+String.format(argFormat, "outputDir")+"optional output directory for extracted images. Defaults to <input>_extra\n");
    }


}
