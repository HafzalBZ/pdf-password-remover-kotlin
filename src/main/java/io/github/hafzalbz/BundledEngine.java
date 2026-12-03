package io.github.hafzalbz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Locale;

final class BundledEngine implements AutoCloseable {
    final Path executable;

    private BundledEngine(Path executable) {
        this.executable = executable;
    }

    static BundledEngine extract() throws IOException {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        if (!os.equals("linux") || !(arch.equals("aarch64") || arch.equals("arm64"))) {
            throw new IOException("Bundled qpdf requires Linux ARM64");
        }
        Path directory = Files.createTempDirectory("pdf-remover-",
            PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        var engine = new BundledEngine(directory.resolve("qpdf"));
        try (var resource = BundledEngine.class.getResourceAsStream("/pdf-remover-engine/qpdf")) {
            if (resource == null) throw new IOException("Bundled qpdf asset is unavailable");
            Files.copy(resource, engine.executable, StandardCopyOption.REPLACE_EXISTING);
            Files.setPosixFilePermissions(engine.executable, PosixFilePermissions.fromString("rwx------"));
            return engine;
        } catch (IOException error) {
            try { engine.close(); } catch (IOException cleanup) { error.addSuppressed(cleanup); }
            throw error;
        }
    }

    @Override public void close() throws IOException {
        Files.deleteIfExists(executable);
        Files.deleteIfExists(executable.getParent());
    }
}
