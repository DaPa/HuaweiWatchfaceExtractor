# Huawei Watchface Extractor

Extracts images as numbered PNG files from `.hwt` archives or a `com.huawei.watchface` file. An archive can contain `com.huawei.watchface` at its root or inside a folder.

## Usage

Java 21 or later is required to run the executable.

On Windows, double-click the executable to select an existing `.hwt` or `com.huawei.watchface` file. The picker starts in the executable's directory. The application attempts to hide its private console, but it may briefly appear or remain visible. Picker and extraction errors are shown in a dialog.

Alternatively, open an associated `.hwt` file or drag and drop an input file onto the executable; extraction errors are shown in a dialog. You can also run it from a command prompt:

```text
HuaweiWatchfaceExtractor-1.0.4.exe input [outputDir]
```

- `input`: an `.hwt` archive (extension is case-insensitive) or a `com.huawei.watchface` file.
- `outputDir`: optional output directory. By default, images are written alongside the input to a directory named `<input>_extra`, including the input's extension.

Use `-?` or `/?` for command-line help. Running without arguments from a command shell also displays help. Command-line extraction errors are logged to the console. Parsing errors after at least one image has been read are treated as the end of the image list, so a damaged file can produce partial output without an error dialog.

Not all watchface formats are supported. If the image marker is absent, extraction fails with an unsupported-format or corrupt-file error; for example, `HsM5Lite_Fit.hwt` uses a payload this extractor cannot currently decode.

## Build

With JDK 21 and Maven installed, run `mvn package`. The build runs the tests and creates `target/HuaweiWatchfaceExtractor-1.0.4.exe` and a shaded JAR in `target`.

GitHub Actions also builds the executable and stores it as a workflow artifact. When a release is published, the workflow builds its tag and attaches the executable to that release. Existing releases are not updated automatically; upload an executable manually or publish a new release after the workflow is in place.