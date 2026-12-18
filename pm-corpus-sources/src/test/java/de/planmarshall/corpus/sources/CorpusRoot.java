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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Names the corpus root of this repository, the directory {@code corpus/} (test helper).
 * <p>
 * The directory is named by the system property {@value #PROPERTY}, which the POM of the module passes to every test
 * run. The corpus root holds {@code sources/} and {@code ATTRIBUTION.md}, and nothing else: the validator reads every
 * JSON file below it that is no source, schema or context as an item, and the item schema is a resource of {@code pm-core}.
 */
// Every datum of this class is a contract: the property name of the build and the directory the build names with it.
final class CorpusRoot {

    /** The system property naming the corpus root. */
    static final String PROPERTY = "pm.corpus.root";

    private CorpusRoot() {
    }

    /**
     * @return the corpus root, an existing directory
     */
    static Path path() {
        var property = System.getProperty(PROPERTY);
        assertNotNull(property, "pm.corpus.root is not set by the build of the module");
        var root = Path.of(property).toAbsolutePath().normalize();
        assertTrue(Files.isDirectory(root), "the corpus root of this repository exists");
        return root;
    }
}
