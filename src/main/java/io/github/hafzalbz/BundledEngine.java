package io.github.hafzalbz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Locale;

final class BundledEngine implements AutoCloseable {
    final Path executable;
    private final Path directory;

    private BundledEngine(Path directory, Path executable) {
        this.directory = directory;
        this.executable = executable;
    }

    static BundledEngine extract() throws IOException {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        String binary = switch (arch) {
            case "aarch64", "arm64" -> "qpdf";
            case "amd64", "x86_64" -> "qpdf-x86_64";
            default -> null;
        };
        boolean mac = os.startsWith("mac");
        boolean windows = os.startsWith("windows");
        if (binary == null || !(os.equals("linux") || mac || (windows && binary.equals("qpdf-x86_64")))) {
            throw new IOException("Unsupported platform for bundled qpdf");
        }
        Path directory = windows ? Files.createTempDirectory("pdf-remover-") : Files.createTempDirectory("pdf-remover-",
            PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        var engine = new BundledEngine(directory, directory.resolve(windows ? "qpdf.exe" : mac ? "bin/qpdf" : "qpdf"));
        try {
            if (windows) {
                copy("windows-x86_64/qpdf.exe", engine.executable);
                for (String dll : WINDOWS_DLLS) copy("windows-x86_64/" + dll, directory.resolve(dll));
            } else if (mac) {
                String archFolder = binary.equals("qpdf") ? "macos-arm64" : "macos-x86_64";
                copy(archFolder + "/bin/qpdf", engine.executable);
                copy(archFolder + "/lib/libqpdf.30.dylib", directory.resolve("lib/libqpdf.30.dylib"));
            } else {
                copy(binary, engine.executable);
            }
            if (!windows) Files.setPosixFilePermissions(engine.executable, PosixFilePermissions.fromString("rwx------"));
            return engine;
        } catch (IOException error) {
            try { engine.close(); } catch (IOException cleanup) { error.addSuppressed(cleanup); }
            throw error;
        }
    }

    private static final String[] WINDOWS_DLLS = {
        "qpdf30.dll", "libgcc_s_seh-1.dll", "libstdc++-6.dll", "libwinpthread-1.dll"
    };

    private static void copy(String asset, Path destination) throws IOException {
        try (var resource = BundledEngine.class.getResourceAsStream("/pdf-remover-engine/" + asset)) {
            if (resource == null) throw new IOException("Bundled qpdf asset is unavailable");
            Files.createDirectories(destination.getParent());
            Files.copy(resource, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override public void close() throws IOException {
        Files.deleteIfExists(executable);
        for (String dll : WINDOWS_DLLS) Files.deleteIfExists(directory.resolve(dll));
        Files.deleteIfExists(directory.resolve("bin"));
        Files.deleteIfExists(directory.resolve("lib/libqpdf.30.dylib"));
        Files.deleteIfExists(directory.resolve("lib"));
        Files.deleteIfExists(directory);
    }
}
