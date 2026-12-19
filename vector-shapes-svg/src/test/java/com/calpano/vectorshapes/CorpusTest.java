package com.calpano.vectorshapes;

import com.calpano.vectorshapes.SvgReader.Fate;
import org.junit.jupiter.api.Test;

import java.util.List;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/** The round trip of the SVG files from GitHub in {@code src/test/resources/corpus}. */
class CorpusTest extends RoundTripTest {

    private static final int FILES = 99;
    private static final Pattern META = Pattern.compile("^(?:ddot\\.it/this )?\\.\\. ?([a-z0-9 ]+?) ?\\.\\. (.+)$");

    CorpusTest() {
        super("corpus");
    }

    @Test
    void everyFileHasItsOriginAndLicense() throws Exception {
        assertThat(files(".svg").size()).isEqualTo(FILES);
        assertThat(files(".meta.ddot").size()).isEqualTo(FILES);
        assertThat(files(".license.txt").size()).isEqualTo(FILES);
        for (Case c : cases) {
            Map<String, String> meta = meta(c.file());
            Path license = c.file().resolveSibling(c.name().replace(".svg", ".license.txt"));
            assertWithMessage(c.name()).that(Files.readString(license, StandardCharsets.ISO_8859_1)).isNotEmpty();
            assertWithMessage(c.name()).that(meta.keySet())
                    .containsAtLeast("source", "repository", "retrieved", "license", "license file", "sha256");
            assertWithMessage(c.name()).that(meta.get("sha256")).isEqualTo(sha256(c.bytes()));
        }
    }

    private static Map<String, String> meta(Path svg) throws IOException {
        Map<String, String> result = new LinkedHashMap<>();
        String name = svg.getFileName().toString().replace(".svg", ".meta.ddot");
        for (String line : Files.readAllLines(svg.resolveSibling(name))) {
            Matcher m = META.matcher(line);
            assertWithMessage(name + ": " + line).that(m.matches()).isTrue();
            result.put(m.group(1), m.group(2));
        }
        return result;
    }

    private static String sha256(byte[] bytes) throws NoSuchAlgorithmException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    /** What was reached once must not get worse. Few files are written in the writer's own style. */
    @Test
    void asManyFilesAreIdenticalAsBefore() {
        assertThat(cases.stream().filter(Case::isIdentical).count()).isAtLeast(2);
        assertThat(cases.stream().filter(Case::isIdenticalRoot).count()).isAtLeast(5);
        assertThat(cases.stream().filter(c -> c.literal().equals(c.drawing().rootXml())).count()).isAtLeast(38);
        assertThat(attributes(Fate.TYPED).count()).isAtLeast(7_560);
    }

    /** Files with other prefixes for the namespaces of SVG: xl: for xlink. */
    @Override
    List<String> namespaceCases() {
        return List.of("0568-ssd.svg");
    }
}
