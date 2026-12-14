package sulcraft.qmkraft.core.diagnostics;

import java.nio.file.Path;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Level;

/** Stable facade. The optional sink can be physically pruned. */
public final class Diagnostics {
    private static volatile DiagnosticProvider provider;

    private Diagnostics() {}

    public static synchronized void initialize(Path gameDirectory) {
        shutdown();
        if (!Boolean.parseBoolean(System.getProperty(
                "qmkraft.diagnostics", "true"))) {
            return;
        }

        try {
            var candidate = ServiceLoader.load(
                DiagnosticProvider.class,
                DiagnosticProvider.class.getClassLoader()
            ).findFirst().orElse(null);
            if (candidate != null) {
                candidate.open(gameDirectory);
                provider = candidate;
            }
        } catch (Exception | LinkageError | ServiceConfigurationError e) {
            unavailable(e);
        }
    }

    public static boolean dedicated() {
        DiagnosticProvider sink = provider;
        return sink != null && sink.healthy();
    }

    public static synchronized void flush() {
        DiagnosticProvider sink = provider;
        if (sink == null) return;

        try {
            sink.flush();
        } catch (Exception | LinkageError e) {
            unavailable(e);
        }
    }

    public static synchronized void shutdown() {
        DiagnosticProvider sink = provider;
        provider = null;

        if (sink == null) return;

        try {
            sink.close();
        } catch (Exception | LinkageError e) {
            unavailable(e);
        }
    }

    static {
        Runtime.getRuntime().addShutdownHook(
            new Thread(Diagnostics::shutdown,
                "QMKraft-Diagnostics-Shutdown")
        );
    }

    public static boolean movementTraceEnabled() {
        return Boolean.getBoolean("qmkraft.movementTrace");
    }

    public static boolean inputTraceEnabled() {
        String value = System.getProperty("qmkraft.debugTouchLog",
            System.getProperty("debugtouchlog", "0"));
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    public static void info(Category category, String message) {
        log(Level.INFO, category, message);
    }

    public static void warn(Category category, String message) {
        log(Level.WARN, category, message);
    }

    public static void error(Category category, String message) {
        log(Level.ERROR, category, message);
    }

    public static void error(
            Category category, String message, Throwable cause) {
        exception(Level.ERROR, category, message, cause);
    }

    public static void warn(
            Category category, String message, Throwable cause) {
        exception(Level.WARN, category, message, cause);
    }

    private static synchronized void exception(
            Level level, Category category,
            String message, Throwable cause) {

        log(level, category, message);

        if (cause == null) return;

        var buffer = new java.io.StringWriter();
        cause.printStackTrace(new java.io.PrintWriter(buffer));

        var lines = buffer.toString().lines().iterator();
        int count = 0;

        while (lines.hasNext() && count < 128) {
            log(level, category, "    " + lines.next());
            count++;
        }

        if (lines.hasNext()) {
            log(level, category, "    [Stack trace truncated]");
        }
    }

    public static void debug(Category category, String message) {
        if (category != Category.INPUT || inputTraceEnabled()) {
            log(Level.DEBUG, category, message);
        }
    }

    public static synchronized void log(Level level, Category category,
                                        String message) {
        if (level == Level.DEBUG
                && category == Category.INPUT
                && !inputTraceEnabled()) return;
        emit(level, category, message);
    }

    /** Trace whose activation is controlled by the caller. */
    public static void trace(Category category, String message) {
        emit(Level.DEBUG, category, message);
    }

    private static synchronized void emit(
            Level level, Category category, String message) {
        String clean = clean(message);
        DiagnosticProvider sink = provider;
        if (sink != null) {
            try {
                sink.write(level, category, clean);
                return;
            } catch (Exception | LinkageError e) {
                provider = null;
                try {
                    sink.close();
                } catch (Exception | LinkageError ignored) {}
                unavailable(e);
            }
        }
        console(level, category, clean);
    }

    private static void unavailable(Throwable e) {
        // Do not log through the broken provider or recursively retry.
        console(Level.WARN, Category.GENERAL,
            "Dedicated diagnostics unavailable; using console ("
            + e.getClass().getSimpleName() + ")");
    }

    private static void console(Level level, Category category, String message) {
        String line = "[QMKraft/" + category + "] " + level + " " + message;
        if (level == Level.WARN || level == Level.ERROR) {
            System.err.println(line);
        } else {
            System.out.println(line);
        }
    }

    private static String clean(String message) {
        // Prevent multiline/terminal-control injection; not a privacy redactor.
        String text = String.valueOf(message);
        int limit = Math.min(text.length(), 4096);
        StringBuilder out = new StringBuilder(limit + 16);
        for (int i = 0; i < limit; i++) {
            char c = text.charAt(i);
            out.append(Character.isISOControl(c) || c == '\u2028'
                || c == '\u2029' ? ' ' : c);
        }
        if (text.length() > limit) out.append(" [truncated]");
        return out.toString();
    }
}
