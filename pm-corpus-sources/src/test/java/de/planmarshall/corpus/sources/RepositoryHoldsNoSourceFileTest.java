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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * No file of a public set is stored anywhere in this repository (PM-WORK-6): no file below the repository root, outside
 * the directories git and the build own, has the SHA-256 that a manifest pins for a file of a source. The validator
 * checks the corpus root alone; a file of a set that is committed beside it, in a test resource or a document, is
 * found here.
 */
// The directories left out are a contract: they are not part of what the repository stores.
@DisplayName("The repository holds no file of a public set")
class RepositoryHoldsNoSourceFileTest {

    private static final Set<String> NOT_STORED = Set.of(".git", "target", ".plan");

    @Test
    @DisplayName("no file of the repository has the hash of a pinned file")
    void noFileHasAPinnedHash() throws Exception {
        var corpus = CorpusRoot.path();
        var repository = corpus.getParent();

        var found = storedPinnedFiles(repository, pinnedHashes(corpus));

        assertEquals(List.of(), found, "files of the repository with a pinned hash");
    }

    @Test
    @DisplayName("a stored copy of a pinned file is found, a file of other content is not")
    void aStoredCopyIsFound(@TempDir Path repository) throws Exception {
        var content = "a line of a public set".getBytes(StandardCharsets.UTF_8);
        Files.createDirectories(repository.resolve("src"));
        Files.write(repository.resolve("src/copy.csv"), content);
        Files.write(repository.resolve("src/other.csv"), "another line".getBytes(StandardCharsets.UTF_8));

        var found = storedPinnedFiles(repository, Set.of(Sha256.hex(content)));

        assertEquals(List.of("src/copy.csv"), found, "only the file with the pinned hash is found");
    }

    @Test
    @DisplayName("the directories git and the build own are not read")
    void ownedDirectoriesAreSkipped(@TempDir Path repository) throws Exception {
        var content = "a line of a public set".getBytes(StandardCharsets.UTF_8);
        Files.createDirectories(repository.resolve("target"));
        Files.write(repository.resolve("target/copy.csv"), content);

        var found = storedPinnedFiles(repository, Set.of(Sha256.hex(content)));

        assertFalse(found.contains("target/copy.csv"), "a file below target is not stored");
    }

    private static Set<String> pinnedHashes(Path corpus) throws IOException {
        var hashes = new HashSet<String>();
        try (Stream<Path> sources = Files.list(corpus.resolve(CorpusImport.SOURCES))) {
            for (var directory : sources.filter(Files::isDirectory).toList()) {
                var file = directory.resolve(CorpusImport.MANIFEST);
                SourceManifestCodec.read(file, Files.readAllBytes(file)).files()
                        .forEach(source -> hashes.add(source.sha256()));
            }
        }
        return hashes;
    }

    private static List<String> storedPinnedFiles(Path repository, Set<String> hashes) throws IOException {
        var found = new ArrayList<String>();
        try (Stream<Path> walk = Files.walk(repository)) {
            for (var file : walk.filter(Files::isRegularFile).sorted().toList()) {
                var relative = repository.relativize(file);
                if (!NOT_STORED.contains(relative.getName(0).toString()) && hashes.contains(hash(file))) {
                    found.add(relative.toString().replace('\\', '/'));
                }
            }
        }
        return found;
    }

    private static String hash(Path file) throws IOException {
        try (var content = Files.newInputStream(file)) {
            return Sha256.hex(content);
        }
    }
}
