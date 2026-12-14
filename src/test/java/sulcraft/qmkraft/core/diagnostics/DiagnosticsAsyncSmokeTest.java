package sulcraft.qmkraft.core.diagnostics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import sulcraft.qmkraft.components.diagnostics.FileDiagnosticProvider;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Level;

public final class DiagnosticsAsyncSmokeTest {

    private static void check(boolean pass, String label) {
        if (!pass) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }

    private static Path game() throws IOException {
        return Files.createTempDirectory("qmkraft-async-test-");
    }

    private static Path logs(Path game) {
        return game.resolve("logs/qmkraft");
    }

    private static void concurrentSubmission() throws Exception {
        Path game = game();
        var provider = new FileDiagnosticProvider();
        provider.open(game);

        try {
            var start = new CountDownLatch(1);

            try (var pool = Executors.newFixedThreadPool(4)) {
                var tasks = new java.util.ArrayList<
                    java.util.concurrent.Future<?>>();

                for (int i = 0; i < 4; i++) {
                    final int producer = i;

                    tasks.add(pool.submit(() -> {
                        start.await();

                        for (int j = 0; j < 100; j++) {
                            provider.write(
                                Level.INFO,
                                Category.GENERAL,
                                "producer-" + producer + "-" + j
                            );
                        }

                        return null;
                    }));
                }

                start.countDown();

                for (var task : tasks) {
                    task.get(10, TimeUnit.SECONDS);
                }
            }

            provider.flush();

            var lines = Files.readAllLines(
                logs(game).resolve("latest.log")
            );

            check(lines.size() == 400,
                "Concurrent producers preserve all 400 events");

            check(lines.stream().distinct().count() == 400,
                "Concurrent producers do not duplicate events");

            check(provider.healthy(),
                "Writer remains healthy after concurrent submissions");

        } finally {
            provider.close();
        }
    }

    private static void saturation() throws Exception {
        Path game = game();
        var provider = new FileDiagnosticProvider();
        provider.open(game);

        try {
            long start = System.nanoTime();

            for (int i = 0; i < 100_000; i++) {
                provider.write(
                    Level.DEBUG,
                    Category.GENERAL,
                    "overload-" + i
                );
            }

            long elapsed = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - start
            );

            System.out.println(
                "100,000 submissions completed in "
                    + elapsed + " ms"
            );

            provider.flush();

            Path errors = logs(game).resolve("errors.log");
            Path previous = logs(game).resolve("errors.log.1");

            String warnings = "";

            if (Files.exists(errors)) {
                warnings += Files.readString(errors);
            }

            if (Files.exists(previous)) {
                warnings += Files.readString(previous);
            }

            check(warnings.contains("queue overloaded; dropped"),
                "Queue saturation reports dropped events");

            check(provider.healthy(),
                "Queue overload does not disable provider");

            provider.write(
                Level.INFO,
                Category.GENERAL,
                "recovered-after-overload"
            );

            provider.flush();

            check(Files.readString(
                logs(game).resolve("latest.log")
            ).contains("recovered-after-overload"),
                "Writer accepts new events after overload");

        } finally {
            provider.close();
        }
    }

    private static void shutdownDrain() throws Exception {
        Path game = game();
        var provider = new FileDiagnosticProvider();
        provider.open(game);

        for (int i = 0; i < 200; i++) {
            provider.write(
                Level.INFO,
                Category.GENERAL,
                "shutdown-" + i
            );
        }

        // Intentionally do not flush first.
        provider.close();

        check(Files.readAllLines(
            logs(game).resolve("latest.log")
        ).size() == 200,
            "Shutdown drains pending events");

        check(!provider.healthy(),
            "Closed provider reports inactive");

        boolean rejected = false;

        try {
            provider.write(
                Level.INFO,
                Category.GENERAL,
                "after-close"
            );
        } catch (IOException expected) {
            rejected = true;
        }

        check(rejected,
            "Closed provider rejects new submissions");

        provider.close();

        check(true, "Repeated shutdown is safe");
    }

    private static void writerFailure() throws Exception {
        Path game = game();

        System.setProperty("qmkraft.diagnostics", "true");
        Diagnostics.initialize(game);

        check(Diagnostics.dedicated(),
            "Failure test starts with working provider");

        // Make the destination unusable AFTER initialization.
        Files.createDirectory(
            logs(game).resolve("latest.log")
        );

        Diagnostics.info(
            Category.GENERAL,
            "trigger-writer-failure"
        );

        long deadline = System.nanoTime()
            + TimeUnit.SECONDS.toNanos(5);

        while (Diagnostics.dedicated()
                && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }

        check(!Diagnostics.dedicated(),
            "Runtime filesystem failure detected");

        Diagnostics.info(
            Category.GENERAL,
            "Console fallback after writer failure"
        );

        Diagnostics.shutdown();

        Path recovered = game();
        Diagnostics.initialize(recovered);

        check(Diagnostics.dedicated(),
            "Provider can recover in a new session");

        Diagnostics.info(
            Category.GENERAL,
            "recovered-provider"
        );

        Diagnostics.flush();

        check(Files.readString(
            logs(recovered).resolve("latest.log")
        ).contains("recovered-provider"),
            "Recovered provider writes successfully");

        Diagnostics.shutdown();
    }

    public static void main(String[] args) throws Exception {
        concurrentSubmission();
        saturation();
        shutdownDrain();
        writerFailure();

        System.out.println(
            "ALL ASYNC DIAGNOSTICS TESTS PASSED"
        );
    }
}
