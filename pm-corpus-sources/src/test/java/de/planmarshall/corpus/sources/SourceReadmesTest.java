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

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The documentation of the sources is complete and its links resolve: the directory {@code corpus/sources} has a
 * {@code README.adoc}, so has every source below it, the README of the directory links each of them, and every relative
 * link of these files reaches a file of the checkout (and, where it names an anchor, a heading of that file).
 */
// Every datum of this class is a contract: the file name the documentation convention gives, and the links' syntax.
@DisplayName("Source READMEs")
class SourceReadmesTest {

    private static final String README = "README.adoc";
    private static final Pattern LINK = Pattern.compile("link:([^\\[\\s]+)\\[");

    @Test
    @DisplayName("the directory and every source have a README whose links resolve")
    void readmesAreComplete() throws Exception {
        var sources = CorpusRoot.path().resolve(CorpusImport.SOURCES);

        assertFalse(directories(sources).isEmpty(), "the corpus has sources");
        assertEquals(List.of(), problems(sources), "the documentation of the sources has no problem");
    }

    @Test
    @DisplayName("a source without a README is reported")
    void missingReadmeReported(@TempDir Path temp) throws Exception {
        var sources = copy(temp);
        Files.delete(directories(sources).getFirst().resolve(README));

        assertFalse(problems(sources).isEmpty(), "a source directory without its README is a problem");
    }

    @Test
    @DisplayName("a link to a missing file or heading is reported")
    void brokenLinkReported(@TempDir Path temp) throws Exception {
        var sources = copy(temp);
        var readme = sources.resolve(README);
        Files.writeString(readme, Files.readString(readme, UTF_8) + "\nlink:no-such-file.adoc[x]\n"
                + "link:../ATTRIBUTION.md#no-such-section[y]\n", UTF_8);

        var problems = problems(sources);

        assertTrue(problems.stream().anyMatch(problem -> problem.contains("no-such-file.adoc")),
                "a link to a missing file is a problem");
        assertTrue(problems.stream().anyMatch(problem -> problem.contains("no-such-section")),
                "a link to a missing heading is a problem");
    }

    /** @return what is wrong with the README files of the directory {@code sources} and of its source directories */
    static List<String> problems(Path sources) throws IOException {
        var problems = new ArrayList<String>();
        var overview = sources.resolve(README);
        if (!Files.isRegularFile(overview)) {
            problems.add("missing: " + overview);
            return problems;
        }
        var overviewText = Files.readString(overview, UTF_8);
        problems.addAll(links(overview));
        for (var directory : directories(sources)) {
            var readme = directory.resolve(README);
            if (!Files.isRegularFile(readme)) {
                problems.add("missing: " + readme);
                continue;
            }
            problems.addAll(links(readme));
            var name = directory.getFileName().toString();
            if (!overviewText.contains("link:" + name + "/" + README + "[")) {
                problems.add("the overview does not link the source " + name);
            }
        }
        return problems;
    }

    private static List<Path> directories(Path sources) throws IOException {
        try (Stream<Path> entries = Files.list(sources)) {
            return entries.filter(Files::isDirectory).sorted().toList();
        }
    }

    /** @return the relative links of a file that reach no file, or a file without the heading they name */
    private static List<String> links(Path file) throws IOException {
        var problems = new ArrayList<String>();
        var matcher = LINK.matcher(Files.readString(file, UTF_8));
        while (matcher.find()) {
            var target = matcher.group(1);
            if (target.startsWith("http://") || target.startsWith("https://")) {
                continue;
            }
            var hash = target.indexOf('#');
            var path = hash < 0 ? target : target.substring(0, hash);
            var resolved = file.getParent().resolve(path).normalize();
            if (!Files.isRegularFile(resolved)) {
                problems.add(file.getFileName() + " links the missing file " + target);
            } else if (hash >= 0 && !hasHeading(resolved, target.substring(hash + 1))) {
                problems.add(file.getFileName() + " links the missing heading " + target);
            }
        }
        return problems;
    }

    /** @return whether the Markdown or AsciiDoc file has a heading whose automatic identifier is the anchor */
    private static boolean hasHeading(Path file, String anchor) throws IOException {
        var markdown = file.toString().endsWith(".md");
        for (var line : Files.readAllLines(file, UTF_8)) {
            var marker = markdown ? "#" : "=";
            if (line.startsWith(marker)) {
                var title = line.replaceFirst("^" + marker + "+\\s+", "").trim();
                var id = markdown ? title.toLowerCase(Locale.ROOT).replace(' ', '-')
                        : "_" + title.toLowerCase(Locale.ROOT).replaceAll("[^\\w\\s.-]", "").replaceAll("[\\s.-]+", "_");
                if (id.equals(anchor)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Copies the sources and the files their links name into a layout of the same shape below {@code temp}. */
    private static Path copy(Path temp) throws IOException {
        var corpus = CorpusRoot.path();
        var repository = corpus.getParent();
        var target = temp.resolve("repository");
        try (Stream<Path> files = Files.walk(repository)) {
            for (var file : files.filter(Files::isRegularFile)
                    .filter(candidate -> isDocumentation(repository, candidate)).toList()) {
                var copy = target.resolve(repository.relativize(file).toString());
                Files.createDirectories(copy.getParent());
                Files.copy(file, copy);
            }
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
        return target.resolve("corpus").resolve(CorpusImport.SOURCES);
    }

    private static boolean isDocumentation(Path repository, Path file) {
        var relative = repository.relativize(file).toString().replace('\\', '/');
        return relative.startsWith("corpus/") && (relative.endsWith(".adoc") || relative.endsWith(".md"))
                || relative.startsWith("pm-corpus-sources/") && relative.endsWith(".adoc")
                && !relative.contains("/target/");
    }
}
