/*
 * Copyright © 2026-present Oliver Wolff
 *
 * SPDX-License-Identifier: LicenseRef-Proprietary
 *
 * All rights reserved. This file is part of plan-marshall-mcp, which is proprietary software.
 * No right to use, copy, modify or distribute this file is granted; see the LICENSE.md file at
 * the root of this repository.
 */
package de.planmarshall.verification.question;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Control of the enforcer rule {@code question-loop} of the root POM: the measurement depends on {@code pm-exec} of
 * {@code pm-mcp-clients} and {@code pm-runtime} of {@code pm-mcp-core} alone among the modules of the product: it starts
 * its workers through the first and builds their Linux arguments from the confinement of the second. A fixture project
 * below {@code src/guard-controls} that depends on another module of the product fails the build in that execution with
 * the rule's message; a fixture that depends on {@code pm-exec}, and one that depends on {@code pm-runtime}, pass it,
 * and the execution runs. A rule that never fails proves nothing, and a rule that never runs would fail nothing.
 */
// Every datum of this class is a contract: the fixtures and the rule's execution id and message are the root POM's.
@DisplayName("Build guard of the repository")
class QuestionLoopBuildGuardsIT {

    private static final String EXECUTION = "enforce (question-loop)";
    private static final String MESSAGE = "pm-question-loop depends on pm-exec (the launcher) and pm-runtime (the confinement of a worker launch) alone among the modules of the product.";

    private record Build(int exitValue, String output) {
    }

    @Test
    @DisplayName("a fixture that depends on another module of the product fails the rule with its message")
    void fixtureFails(@TempDir Path temp) throws Exception {
        var build = build("question-loop-other-module", temp);
        var output = build.output();

        assertNotEquals(0, build.exitValue(), output);
        assertTrue(output.contains(EXECUTION), output);
        assertTrue(output.contains(MESSAGE), output);
        assertTrue(output.contains("BUILD FAILURE"), output);
    }

    @Test
    @DisplayName("a fixture that depends on pm-exec alone passes the rule, and the rule runs")
    void fixturePasses(@TempDir Path temp) throws Exception {
        var build = build("question-loop-exec-allowed", temp);
        var output = build.output();

        assertEquals(0, build.exitValue(), output);
        assertTrue(output.contains(EXECUTION), output);
        assertTrue(output.contains("BUILD SUCCESS"), output);
    }

    @Test
    @DisplayName("a fixture that depends on pm-runtime passes the rule, and the rule runs")
    void runtimeFixturePasses(@TempDir Path temp) throws Exception {
        var build = build("question-loop-runtime-allowed", temp);
        var output = build.output();

        assertEquals(0, build.exitValue(), output);
        assertTrue(output.contains(EXECUTION), output);
        assertTrue(output.contains("BUILD SUCCESS"), output);
    }

    /**
     * Builds a fixture to its {@code validate} phase, started in the directory of the fixture and with the settings of
     * the repository named explicitly, because the fixture has no {@code .mvn} of its own. The output goes to a file, so
     * that the time limit applies to a build that hangs.
     */
    private static Build build(String fixture, Path temp) throws Exception {
        var root = Path.of(System.getProperty("pm.root"));
        var pom = root.resolve("src/guard-controls").resolve(fixture).resolve("pom.xml");
        var log = temp.resolve("fixture.log");
        var command = List.of(root.resolve("mvnw").toString(), "-B", "--no-transfer-progress", "-gs",
                root.resolve(".mvn/settings.xml").toString(), "-f", pom.toString(), "validate");
        var process = new ProcessBuilder(command).directory(pom.getParent().toFile()).redirectErrorStream(true)
                .redirectOutput(log.toFile()).start();
        if (!process.waitFor(5, TimeUnit.MINUTES)) {
            // mvnw is a script and Maven its child: both are ended, and the log is read when they are gone
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly().waitFor(30, TimeUnit.SECONDS);
            var report = "the build of the fixture did not end:\n" + Files.readString(log);
            fail(report);
        }
        return new Build(process.exitValue(), Files.readString(log));
    }
}
