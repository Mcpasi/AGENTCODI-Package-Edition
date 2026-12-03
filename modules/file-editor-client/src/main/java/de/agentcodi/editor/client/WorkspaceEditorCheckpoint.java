package de.agentcodi.editor.client;

import de.agentcodi.editor.WorkspaceEditorDocument;
import de.agentcodi.editor.WorkspaceEditorLimits;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.EnumSet;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/** Local checkpoint of editable workspace files taken before a Codex turn. */
public final class WorkspaceEditorCheckpoint {
    private static final long MAX_BYTES = 64L * 1024 * 1024;
    private static final int MAX_FILES = 16_384;
    private static final int MAX_ENTRIES = 65_536;
    private static final int MAX_DEPTH = 64;
    private static final Object CAPTURE_LOCK = new Object();

    private final Path workspace;
    private final Path archive;
    private final WorkspaceFileEditor editor;

    public WorkspaceEditorCheckpoint(Path workspace, Path archive, WorkspaceFileEditor editor) {
        this.workspace = workspace.toAbsolutePath().normalize();
        this.archive = archive.toAbsolutePath().normalize();
        if (this.archive.startsWith(this.workspace)) {
            throw new IllegalArgumentException("Checkpoint must be stored outside the workspace");
        }
        this.editor = editor;
    }

    public void capture() throws IOException {
        synchronized (CAPTURE_LOCK) {
            checkInterrupted();
            if (!Files.isDirectory(workspace, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Checkpoint source must be a workspace directory");
            }
            Path staged = archive.resolveSibling(archive.getFileName() + ".tmp");
            Files.deleteIfExists(staged);
            try {
                try (ZipOutputStream output = new ZipOutputStream(new BufferedOutputStream(
                    Files.newOutputStream(staged, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
                ))) {
                    output.setLevel(Deflater.BEST_SPEED);
                    Files.walkFileTree(workspace, EnumSet.noneOf(FileVisitOption.class), MAX_DEPTH,
                        new Capture(output));
                }
                checkInterrupted();
                Files.move(staged, archive, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(staged);
            }
        }
    }

    public WorkspaceEditorDocument previous(String relativePath) throws IOException {
        if (!Files.isRegularFile(archive, LinkOption.NOFOLLOW_LINKS)) { return null; }
        try (ZipFile checkpoint = new ZipFile(archive.toFile())) {
            ZipEntry entry = checkpoint.getEntry(relativePath);
            if (entry == null || entry.isDirectory()) { return null; }
            long size = entry.getSize();
            if (size < 0 || size > WorkspaceEditorLimits.MAXIMUM_FILE_BYTES) {
                throw new IOException("Checkpoint entry exceeds the editor limit");
            }
            byte[] bytes = new byte[(int) size];
            try (DataInputStream input = new DataInputStream(checkpoint.getInputStream(entry))) {
                input.readFully(bytes);
                if (input.read() != -1) { throw new IOException("Checkpoint entry size changed"); }
            }
            CRC32 checksum = new CRC32();
            checksum.update(bytes);
            if (checksum.getValue() != entry.getCrc()) { throw new IOException("Checkpoint entry is damaged"); }
            return WorkspaceFileEditor.decode(relativePath, bytes);
        }
    }

    private static void checkInterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedIOException("Workspace checkpoint interrupted");
        }
    }

    private final class Capture extends SimpleFileVisitor<Path> {
        private final ZipOutputStream output;
        private int entries;
        private int files;
        private long bytes;

        Capture(ZipOutputStream output) { this.output = output; }

        @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes)
            throws IOException {
            if (limitReached()) { return FileVisitResult.TERMINATE; }
            return ".git".equals(directory.getFileName().toString())
                ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
        }

        @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
            if (limitReached()) { return FileVisitResult.TERMINATE; }
            if (!attributes.isRegularFile() || ".git".equals(file.getFileName().toString())
                || attributes.size() > WorkspaceEditorLimits.MAXIMUM_FILE_BYTES
                || attributes.size() > MAX_BYTES - bytes) {
                return FileVisitResult.CONTINUE;
            }
            String relativePath = workspace.relativize(file).toString();
            final byte[] contents;
            try {
                // Use the same bounded, link-safe read and UTF-8 validation as the editor.
                contents = editor.open(relativePath).getSavedBytes();
            } catch (IOException unsupportedOrChanged) {
                return FileVisitResult.CONTINUE;
            }
            if (contents.length > MAX_BYTES - bytes) { return FileVisitResult.CONTINUE; }
            output.putNextEntry(new ZipEntry(relativePath));
            output.write(contents);
            output.closeEntry();
            files++;
            bytes += contents.length;
            return FileVisitResult.CONTINUE;
        }

        @Override public FileVisitResult visitFileFailed(Path file, IOException error) throws IOException {
            if (workspace.equals(file)) { throw error; }
            return limitReached() ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
        }

        private boolean limitReached() throws IOException {
            checkInterrupted();
            return entries++ >= MAX_ENTRIES || files >= MAX_FILES || bytes >= MAX_BYTES;
        }
    }
}
