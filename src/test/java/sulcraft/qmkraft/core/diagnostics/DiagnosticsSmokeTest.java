package sulcraft.qmkraft.core.diagnostics;

import java.nio.file.Files;
import java.nio.file.Path;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

public final class DiagnosticsSmokeTest {
    private static void check(boolean pass, String label) {
        if (!pass) throw new AssertionError(label);
        System.out.println("PASS: " + label);
    }

    public static void main(String[] args) throws Exception {
        Path game = Files.createTempDirectory("qmkraft-diagnostics-");
        Path logs = game.resolve("logs/qmkraft");
        System.setProperty("qmkraft.diagnostics", "true");
        System.setProperty("qmkraft.debugTouchLog", "0");
        Diagnostics.initialize(game);

        if (args.length > 0 && args[0].equals("pruned")) {
            check(!Diagnostics.dedicated(), "Provider physically absent");
            Diagnostics.info(Category.GENERAL, "Fallback remains usable");
            check(!Files.exists(logs), "Pruned provider creates no files");
            return;
        }

        check(Diagnostics.dedicated(), "Provider discovered");
        Diagnostics.info(Category.INPUTPACKS, "Profile loaded");
        Diagnostics.warn(Category.COMPATIBILITY, "Adapter unavailable");
        Diagnostics.error(Category.GENERAL, "test\nerror");
        Diagnostics.debug(Category.INPUT, "disabled trace");
        Diagnostics.flush();

        check(Files.readString(logs.resolve("latest.log")).contains("Profile loaded"),
            "Aggregate log");
        check(Files.readString(logs.resolve("inputpacks.log")).contains("Profile loaded"),
            "Input pack category");
        check(Files.readString(logs.resolve("compatibility.log")).contains("Adapter unavailable"),
            "Compatibility category");
        check(Files.readString(logs.resolve("errors.log")).contains("test error"),
            "Errors and sanitized line breaks");
        check(!Files.exists(logs.resolve("input.log")), "Input trace off");

        System.clearProperty("qmkraft.movementTrace");
        check(!Diagnostics.movementTraceEnabled(),
            "Movement trace disabled by default");

        System.setProperty("qmkraft.movementTrace", "true");
        check(Diagnostics.movementTraceEnabled(),
            "Movement trace independently enabled");
        System.clearProperty("qmkraft.movementTrace");

        Diagnostics.trace(Category.INPUT, "independent trace");
        Diagnostics.flush();

        String independent = Files.readString(
            logs.resolve("input.log"));

        check(independent.contains("independent trace"),
            "Independent trace bypasses SDL debug switch");

        check(!independent.contains("disabled trace"),
            "Ordinary debug remains disabled");

        System.setProperty("qmkraft.debugTouchLog", "1");
        Diagnostics.debug(Category.INPUT, "enabled trace");
        Diagnostics.flush();
        check(Files.readString(logs.resolve("input.log")).contains("enabled trace"),
            "Input trace opt-in");
        Files.write(logs.resolve("latest.log"), new byte[1024 * 1024]);
        Diagnostics.info(Category.GENERAL, "after rotation");
        Diagnostics.flush();
        check(Files.size(logs.resolve("latest.log.1")) == 1024 * 1024,
            "Bounded size rotation");
        Diagnostics.initialize(game);
        Diagnostics.info(Category.GENERAL, "new session");
        Diagnostics.flush();
        check(Files.readString(logs.resolve("latest.log.1")).contains("after rotation"),
            "Previous session retained");

        System.setProperty("qmkraft.diagnostics", "false");
        Path disabled = Files.createTempDirectory("qmkraft-disabled-");
        Diagnostics.initialize(disabled);
        Diagnostics.info(Category.GENERAL, "Disabled fallback");
        check(!Diagnostics.dedicated() && !Files.exists(disabled.resolve("logs")),
            "Disabled mode creates no files");

        System.setProperty("qmkraft.diagnostics", "true");
        Diagnostics.initialize(Files.createTempFile("qmkraft-unwritable-", ".tmp"));
        check(!Diagnostics.dedicated(), "Unusable log location falls back");
        Diagnostics.info(Category.GENERAL, "Continues without files");
        System.out.println("ALL DIAGNOSTICS TESTS PASSED");
    }
}
