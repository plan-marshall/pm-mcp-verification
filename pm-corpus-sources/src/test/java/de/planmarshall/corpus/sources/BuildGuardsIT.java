/*
 * Copyright © 2026-present Oliver Wolff
 *
 * SPDX-License-Identifier: LicenseRef-Proprietary
 *
 * All rights reserved. This file is part of plan-marshall-mcp, which is proprietary software.
 * No right to use, copy, modify or distribute this file is granted; see the LICENSE.md file at
 * the root of this repository.
 */
package de.planmarshall.corpus.sources;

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
 * Control of the enforcer rule {@code corpus-sources} of the root POM (PM-IMPL-1): a module of this repository depends
 * on {@code pm-core} and {@code pm-api} alone among the modules of the product, because it reads the item format and
 * the validator of the engine and nothing else of it. A fixture project below {@code src/guard-controls} that depends on
 * another module of the product fails the build in that execution with the rule's message; a fixture that depends on
 * {@code pm-core} passes it, and the execution runs. A rule that never fails proves nothing, and a rule that never
 * runs would fail nothing.
 */
// Every datum of this class is a contract: the fixtures and the rule's execution id and message are the root POM's.
@DisplayName("Build guard of the repository")
class BuildGuardsIT {

    private static final String EXECUTION = "enforce (corpus-sources)";
    private static final String MESSAGE = "pm-corpus-sources depends on pm-core and pm-api alone among the modules of the product.";

    private record Build(int exitValue, String output) {
    }

    @Test
    @DisplayName("a fixture that depends on a module of the product fails the rule with its message")
    void fixtureFails(@TempDir Path temp) throws Exception {
        var build = build("corpus-sources-product-module", temp);
        var output = build.output();

        assertNotEquals(0, build.exitValue(), output);
        assertTrue(output.contains(EXECUTION), output);
        assertTrue(output.contains(MESSAGE), output);
        assertTrue(output.contains("BUILD FAILURE"), output);
    }

    @Test
    @DisplayName("a fixture that depends on pm-core alone passes the rule, and the rule runs")
    void fixturePasses(@TempDir Path temp) throws Exception {
        var build = build("corpus-sources-core-allowed", temp);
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
