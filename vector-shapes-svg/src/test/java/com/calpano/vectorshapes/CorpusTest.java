package com.calpano.vectorshapes;

import com.calpano.vectorshapes.SvgReader.Attribute;
import com.calpano.vectorshapes.SvgReader.Drawing;
import com.calpano.vectorshapes.SvgReader.Fate;
import com.calpano.vectorshapes.SvgReader.Syntax;
import com.calpano.vectorshapes.element.SvgElement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/**
 * Reads the SVG files in {@code src/test/resources/corpus} into the model, writes them again and compares the bytes.
 * What differs, and why, is written to {@code target/corpus-report.adoc}, the drawings to {@code target/corpus-written}.
 */
class CorpusTest {

    private static final int FILES = 487;
    private static final Pattern ENCODING = Pattern.compile("^<\\?xml[^>]*encoding=[\"']([\\w.-]+)[\"']");
    private static final Pattern META = Pattern.compile("^(?:ddot\\.it/this )?\\.\\. ?([a-z0-9 ]+?) ?\\.\\. (.+)$");

    /** A value that is written differently than in the file. */
    private record Change(Attribute attribute, String written) {
    }

    /** A file, what was read from it, and what was written again. */
    private record Case(Path file, byte[] bytes, Charset charset, Drawing drawing, String literal, String typed,
                        List<Change> changes) {

        String name() {
            return file.getFileName().toString();
        }

        boolean isIdentical() {
            return Arrays.equals(typed.getBytes(charset), bytes);
        }

        boolean isIdenticalRoot() {
            return typed.equals(drawing.rootXml());
        }

        boolean isIdenticalLiterally() {
            return Arrays.equals(literal.getBytes(charset), bytes);
        }
    }

    private static final List<Case> CASES = new ArrayList<>();

    @BeforeAll
    static void roundTrip() throws Exception {
        for (Path file : files(".svg")) {
            byte[] bytes = Files.readAllBytes(file);
            Charset charset = charset(bytes);
            String text = new String(bytes, charset);
            try {
                Drawing drawing = SvgReader.typed(text);
                Drawing literal = SvgReader.literal(text);
                CASES.add(new Case(file, bytes, charset, drawing, SvgReader.WRITER.write(literal.svg()),
                        SvgReader.WRITER.write(drawing.svg()), changes(drawing)));
            } catch (Exception e) {
                throw new AssertionError("cannot read " + file, e);
            }
        }
        Path written = Files.createDirectories(Path.of("target", "corpus-written"));
        for (Case c : CASES) {
            Files.write(written.resolve(c.name()), c.typed().getBytes(c.charset()));
        }
        Files.writeString(Path.of("target", "corpus-report.adoc"), report());
    }

    private static List<Path> files(String suffix) throws IOException, URISyntaxException {
        Path corpus = Path.of(CorpusTest.class.getResource("/corpus").toURI());
        try (Stream<Path> files = Files.list(corpus)) {
            return files.filter(f -> f.toString().endsWith(suffix)).sorted().toList();
        }
    }

    private static Charset charset(byte[] bytes) {
        if (bytes[0] == (byte) 0xFE && bytes[1] == (byte) 0xFF || bytes[0] == (byte) 0xFF && bytes[1] == (byte) 0xFE) {
            return StandardCharsets.UTF_16;
        }
        Matcher encoding = ENCODING.matcher(new String(bytes, StandardCharsets.ISO_8859_1));
        return encoding.find() ? Charset.forName(encoding.group(1)) : StandardCharsets.UTF_8;
    }

    /** The attributes in document order, like {@link Drawing#attributes()}, where the written text is another one. */
    private static List<Change> changes(Drawing drawing) {
        List<String> written = new ArrayList<>();
        drawing.svg().visit(element -> written.addAll(texts(element)));
        List<Change> result = new ArrayList<>();
        for (int i = 0; i < written.size(); i++) {
            Attribute attribute = drawing.attributes().get(i);
            if (!written.get(i).equals(attribute.text())) {
                result.add(new Change(attribute, written.get(i)));
            }
        }
        return result;
    }

    private static List<String> texts(SvgElement<?> element) {
        return element.attributeNames().stream().map(element::attribute).toList();
    }

    @Test
    void everyFileHasItsOriginAndLicense() throws Exception {
        assertThat(files(".svg").size()).isEqualTo(FILES);
        assertThat(files(".meta.ddot").size()).isEqualTo(FILES);
        assertThat(files(".license.txt").size()).isEqualTo(FILES);
        for (Case c : CASES) {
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

    /** What the model wrote once, it reads and writes without changing a byte. */
    @Test
    void secondRoundTripChangesNothing() throws Exception {
        for (Case c : CASES) {
            Drawing again = SvgReader.typed(c.typed());
            assertWithMessage(c.name()).that(SvgReader.WRITER.write(again.svg())).isEqualTo(c.typed());
        }
    }

    /** With values left as text, only other ways to write the same XML differ, and the reader names each. */
    @Test
    void literalRoundTripDiffersOnlyInXmlSyntax() {
        for (Case c : CASES) {
            assertWithMessage(c.name() + " " + c.drawing().syntax()).that(c.isIdenticalLiterally())
                    .isEqualTo(c.drawing().syntax().isEmpty());
        }
    }

    /** Typed values add only the differences in {@link Change}s. */
    @Test
    void typedRoundTripDiffersOnlyInSyntaxAndValues() {
        for (Case c : CASES) {
            assertWithMessage(c.name()).that(c.typed().equals(c.literal())).isEqualTo(c.changes().isEmpty());
            assertWithMessage(c.name()).that(c.isIdentical())
                    .isEqualTo(c.drawing().syntax().isEmpty() && c.changes().isEmpty());
        }
    }

    /** What was reached once must not get worse. Few files are written in the writer's own style. */
    @Test
    void asManyFilesAreIdenticalAsBefore() {
        assertThat(CASES.stream().filter(Case::isIdentical).count()).isAtLeast(4);
        assertThat(CASES.stream().filter(Case::isIdenticalRoot).count()).isAtLeast(17);
        assertThat(CASES.stream().filter(c -> c.literal().equals(c.drawing().rootXml())).count()).isAtLeast(175);
        assertThat(attributes(Fate.TYPED).count()).isAtLeast(73_618);
    }

    private static String report() {
        StringBuilder b = new StringBuilder("= Round Trip of the SVG Corpus\n\n");
        row(b, "files", CASES.size());
        row(b, "byte-identical", CASES.stream().filter(Case::isIdentical).count());
        row(b, "root element byte-identical", CASES.stream().filter(Case::isIdenticalRoot).count());
        row(b, "byte-identical with values left as text", CASES.stream().filter(Case::isIdenticalLiterally).count());
        row(b, "root element byte-identical with values left as text",
                CASES.stream().filter(c -> c.literal().equals(c.drawing().rootXml())).count());
        row(b, "no value changed", CASES.stream().filter(c -> c.changes().isEmpty()).count());
        row(b, "nothing unknown to the model", CASES.stream().filter(c -> c.drawing().unknown().isEmpty()
                && c.drawing().attributes().stream().allMatch(a -> a.fate() != Fate.UNKNOWN)).count());

        b.append("\n== XML Syntax the Model Does Not Keep, by Files\n\n");
        for (Syntax syntax : Syntax.values()) {
            row(b, "`+" + syntax.meaning() + "+`", CASES.stream().filter(c -> c.drawing().syntax().contains(syntax)).count());
        }

        b.append("\n== Values Written Differently, by Type\n\n");
        Map<String, List<Change>> changes = new TreeMap<>();
        for (Case c : CASES) {
            for (Change change : c.changes()) {
                changes.computeIfAbsent(change.attribute().typed().typeName(), t -> new ArrayList<>()).add(change);
            }
        }
        changes.forEach((type, list) -> {
            row(b, type, list.size());
            list.stream().filter(x -> x.written().length() < 50 && x.attribute().text().length() < 50).limit(4)
                    .forEach(x -> b.append("** ").append(x.attribute().name()).append(": `+").append(x.attribute().text())
                            .append("+` -> `+").append(x.written()).append("+`\n"));
        });

        b.append("\n== Attributes\n\n");
        for (Fate fate : Fate.values()) {
            row(b, fate.name().toLowerCase(), attributes(fate).count());
        }
        b.append("\n=== Values That Stayed Text\n\n");
        top(b, attributes(Fate.TEXT).map(a -> a.name() + "=" + (a.text().length() > 40 ? a.text().substring(0, 40) + "..." : a.text())));
        b.append("\n=== Unknown Attributes\n\n");
        top(b, attributes(Fate.UNKNOWN).map(a -> a.tag() + "/" + a.name()));

        b.append("\n== Unknown Elements, by Files\n\n");
        top(b, CASES.stream().flatMap(c -> c.drawing().unknown().keySet().stream()));

        b.append("\n== Byte-identical Files\n\n");
        CASES.stream().filter(Case::isIdentical).forEach(c -> b.append("* ").append(c.name()).append('\n'));
        return b.toString();
    }

    private static Stream<Attribute> attributes(Fate fate) {
        return CASES.stream().flatMap(c -> c.drawing().attributes().stream()).filter(a -> a.fate() == fate);
    }

    private static void row(StringBuilder b, String label, long count) {
        b.append("* ").append(count).append(' ').append(label).append('\n');
    }

    /** The 40 most frequent. */
    private static void top(StringBuilder b, Stream<String> keys) {
        Map<String, Integer> counts = new TreeMap<>();
        keys.forEach(k -> counts.merge(k, 1, Integer::sum));
        counts.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).limit(40)
                .forEach(e -> row(b, "`+" + e.getKey().replace('\n', ' ') + "+`", e.getValue()));
    }
}
