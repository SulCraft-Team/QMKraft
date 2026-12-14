package sulcraft.qmkraft.components.diagnostics;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider;

/**
 * Embedded, removable filesystem sink. Only ordinary diagnostic events;
 * no hooks into Minecraft's global logger or raw input stream.
 */
public final class FileDiagnosticProvider implements DiagnosticProvider {
    private static final long MAX_BYTES = 1024 * 1024;
    private Path directory;

    private static final int QUEUE_CAPACITY = 4096;
    private static final long TIMEOUT_MS = 5000;

    private record Event(
        Instant time,
        Level level,
        Category category,
        String message
    ) {}

    private final ArrayBlockingQueue<Event> queue =
        new ArrayBlockingQueue<>(QUEUE_CAPACITY);

    private final AtomicLong dropped = new AtomicLong();
    private final AtomicLong submitted = new AtomicLong();
    private final AtomicLong completed = new AtomicLong();

    private volatile IOException failure;
    private volatile boolean accepting;
    private Thread worker;

    @Override
    public synchronized void open(Path gameDirectory) throws IOException {
        directory = gameDirectory.resolve("logs").resolve("qmkraft");
        Files.createDirectories(directory);
        // A new process starts a new session. Retain one preceding file.
        for (String name : new String[] {
                "latest.log", "errors.log", "compatibility.log",
                "inputpacks.log", "settings.log", "input.log" }) {
            rotate(directory.resolve(name));
        }

        accepting = true;
        worker = new Thread(this::runWriter,
            "QMKraft-Diagnostics-Writer");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public synchronized void write(
            Level level, Category category,
            String message) throws IOException {

        checkHealth();

        if (!accepting) {
            throw new IOException("Diagnostics provider closed");
        }

        Event event = new Event(
            Instant.now(), level, category, message
        );

        if (queue.offer(event)) {
            submitted.incrementAndGet();
        } else {
            dropped.incrementAndGet();
        }
    }

    @Override
    public boolean healthy() {
        return accepting && failure == null;
    }

    private void checkHealth() throws IOException {
        if (failure != null) {
            throw new IOException("Diagnostics writer failed", failure);
        }
    }

    private void reportDropped() throws IOException {
        long count = dropped.get();

        if (count > 0) {
            writeEvent(new Event(
                Instant.now(),
                Level.WARN,
                Category.GENERAL,
                "Diagnostics queue overloaded; dropped "
                    + count + " events"
            ));

            dropped.addAndGet(-count);
        }
    }

    private void runWriter() {
        try {
            while (accepting || !queue.isEmpty()) {
                Event event = queue.poll(
                    100, TimeUnit.MILLISECONDS
                );

                if (event != null) {
                    writeEvent(event);
                    reportDropped();
                    completed.incrementAndGet();
                } else {
                    reportDropped();
                }
            }

            reportDropped();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            failure = new IOException(
                "Diagnostics writer interrupted", e
            );
        } catch (Exception e) {
            failure = new IOException(
                "Diagnostics writer failed", e
            );
        } finally {
            accepting = false;

            if (failure != null) {
                System.err.println(
                    "[QMKraft/Diagnostics] "
                    + failure.getMessage()
                    + "; queued events lost: " + queue.size()
                );
            }
        }
    }

    @Override
    public synchronized void flush() throws IOException {
        long target = submitted.get();
        long deadline = System.nanoTime()
            + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MS);

        while (completed.get() < target || dropped.get() > 0) {
            checkHealth();

            if (System.nanoTime() >= deadline) {
                throw new IOException("Diagnostics flush timed out");
            }

            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Diagnostics flush interrupted", e);
            }
        }

        checkHealth();
    }

    @Override
    public synchronized void close() throws IOException {
        accepting = false;

        if (worker == null) return;

        try {
            worker.join(TIMEOUT_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Diagnostics shutdown interrupted", e);
        }

        if (worker.isAlive()) {
            worker.interrupt();
            throw new IOException("Diagnostics shutdown timed out");
        }

        checkHealth();
    }

    private void writeEvent(Event event) throws IOException {
        Level level = event.level();
        Category category = event.category();

        String line = event.time() + " [" + level + "] ["
            + category + "] " + event.message() + "\n";
        byte[] bytes = line.getBytes(StandardCharsets.UTF_8);

        append("latest.log", bytes);
        switch (category) {
            case COMPATIBILITY -> append("compatibility.log", bytes);
            case INPUTPACKS -> append("inputpacks.log", bytes);
            case SETTINGS -> append("settings.log", bytes);
            case INPUT -> append("input.log", bytes);
            case GENERAL -> {}
        }
        if (level == Level.WARN || level == Level.ERROR) {
            append("errors.log", bytes);
        }
    }

    private void append(String name, byte[] bytes) throws IOException {
        Path path = directory.resolve(name);
        if (Files.exists(path) && Files.size(path) + bytes.length > MAX_BYTES) {
            rotate(path);
        }
        Files.write(path, bytes, StandardOpenOption.CREATE,
            StandardOpenOption.APPEND);
    }

    private static void rotate(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.move(path, path.resolveSibling(path.getFileName() + ".1"),
                StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
