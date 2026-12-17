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
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The source validator accepts the corpus root of this repository (PM-WORK-6, PM-TEST-6): the manifests and overlays
 * of its sources, their attribution, and no file of a source stored below it. It reads no dataset: the fetch is the
 * corpus test's, which runs by hand and on a schedule.
 */
// This class carries no datum of its own: the corpus root of the repository is the only input.
@DisplayName("Corpus root validation")
class CorpusRootValidationTest {

    @Test
    @DisplayName("the corpus root of this repository has no violation")
    void corpusRootIsValid() {
        var corpus = CorpusRoot.path();

        var violations = new SourceValidator(corpus).validate();

        assertEquals(List.of(), violations, "the corpus root reports no violation");
    }

    @Test
    @DisplayName("the corpus root names at least one source with its attribution")
    void corpusRootHasSources() throws Exception {
        var sources = CorpusRoot.path().resolve(CorpusImport.SOURCES);

        try (var entries = Files.list(sources)) {
            assertFalse(entries.toList().isEmpty(), "the corpus root has a source");
        }
    }
}
