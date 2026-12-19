package com.calpano.vectorshapes;

import com.calpano.vectorshapes.SvgReader.Attribute;
import com.calpano.vectorshapes.SvgReader.Drawing;
import com.calpano.vectorshapes.SvgReader.Fate;
import com.calpano.vectorshapes.SvgReader.Syntax;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.read.SvgParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/**
 * Reads the SVG files of a folder into the model, writes them again and compares the bytes.
 * What differs, and why, is written to {@code target/<folder>-report.adoc}, the drawings to {@code target/<folder>-written}.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class RoundTripTest {

    private static final Pattern ENCODING = Pattern.compile("^<\\?xml[^>]*encoding=[\"']([\\w.-]+)[\"']");

    /** A value that is written differently than in the file. */
    record Change(Attribute attribute, String written) {
    }

    /** A file, what was read from it, and what was written again. */
    record Case(String name, Path file, byte[] bytes, Charset charset, Drawing drawing, String literal, String typed,
                        List<Change> changes) {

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

    private final String folder;
    final List<Case> cases = new ArrayList<>();

    /** Takes a folder of the test resources, with its subfolders. */
    RoundTripTest(String folder) {
        this.folder = folder;
    }

    @BeforeAll
    void roundTrip() throws Exception {
        for (Path file : files(".svg")) {
            byte[] bytes = Files.readAllBytes(file);
            Charset charset = charset(bytes);
            String text = new String(bytes, charset);
            try {
                Drawing drawing = SvgReader.typed(text);
                Drawing literal = SvgReader.literal(text);
                cases.add(new Case(root().relativize(file).toString(), file, bytes, charset, drawing, SvgReader.WRITER.write(literal.svg()),
                        SvgReader.WRITER.write(drawing.svg()), changes(drawing)));
            } catch (Exception e) {
                throw new AssertionError("cannot read " + file, e);
            }
        }
        Path written = Files.createDirectories(Path.of("target", folder + "-written"));
        for (Case c : cases) {
            Path target = written.resolve(c.name());
            Files.createDirectories(target.getParent());
            Files.write(target, c.typed().getBytes(c.charset()));
        }
        Files.writeString(Path.of("target", folder + "-report.adoc"), report());
    }

    private Path root() throws URISyntaxException {
        return Path.of(RoundTripTest.class.getResource("/" + folder).toURI());
    }

    final List<Path> files(String suffix) throws IOException, URISyntaxException {
        try (Stream<Path> files = Files.walk(root())) {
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

    /** What the model wrote once, it reads and writes without changing a byte. */
    @Test
    void secondRoundTripChangesNothing() throws Exception {
        for (Case c : cases) {
            Drawing again = SvgReader.typed(c.typed());
            assertWithMessage(c.name()).that(SvgReader.WRITER.write(again.svg())).isEqualTo(c.typed());
        }
    }

    /**
     * The public parser reads what the test reader does: written again, both give the same text. Except where the
     * parser knows namespaces, which the test reader takes as prefixes.
     */
    @Test
    void parserReadsAsTheTestReader() {
        List<String> differ = new ArrayList<>();
        for (Case c : cases) {
            if (!SvgReader.WRITER.write(SvgParser.DEFAULT.parse(c.bytes())).equals(c.typed())) {
                differ.add(c.name());
            }
        }
        assertThat(differ).containsExactlyElementsIn(namespaceCases());
    }

    /** The files where the parser and the test reader differ, as the parser knows namespaces. */
    abstract List<String> namespaceCases();

    /** With values left as text, only other ways to write the same XML differ, and the reader names each. */
    @Test
    void literalRoundTripDiffersOnlyInXmlSyntax() {
        for (Case c : cases) {
            assertWithMessage(c.name() + " " + c.drawing().syntax()).that(c.isIdenticalLiterally())
                    .isEqualTo(c.drawing().syntax().isEmpty());
        }
    }

    /** Typed values add only the differences in {@link Change}s. */
    @Test
    void typedRoundTripDiffersOnlyInSyntaxAndValues() {
        for (Case c : cases) {
            assertWithMessage(c.name()).that(c.typed().equals(c.literal())).isEqualTo(c.changes().isEmpty());
            assertWithMessage(c.name()).that(c.isIdentical())
                    .isEqualTo(c.drawing().syntax().isEmpty() && c.changes().isEmpty());
        }
    }

    private String report() {
        StringBuilder b = new StringBuilder("= Round Trip of the SVG Files in " + folder + "\n\n");
        row(b, "files", cases.size());
        row(b, "byte-identical", cases.stream().filter(Case::isIdentical).count());
        row(b, "root element byte-identical", cases.stream().filter(Case::isIdenticalRoot).count());
        row(b, "byte-identical with values left as text", cases.stream().filter(Case::isIdenticalLiterally).count());
        row(b, "root element byte-identical with values left as text",
                cases.stream().filter(c -> c.literal().equals(c.drawing().rootXml())).count());
        row(b, "no value changed", cases.stream().filter(c -> c.changes().isEmpty()).count());
        row(b, "nothing unknown to the model", cases.stream().filter(c -> c.drawing().unknown().isEmpty()
                && c.drawing().attributes().stream().allMatch(a -> a.fate() != Fate.UNKNOWN)).count());

        b.append("\n== XML Syntax the Model Does Not Keep, by Files\n\n");
        for (Syntax syntax : Syntax.values()) {
            row(b, "`+" + syntax.meaning() + "+`", cases.stream().filter(c -> c.drawing().syntax().contains(syntax)).count());
        }

        b.append("\n== Values Written Differently, by Type\n\n");
        Map<String, List<Change>> changes = new TreeMap<>();
        for (Case c : cases) {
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
        top(b, cases.stream().flatMap(c -> c.drawing().unknown().keySet().stream()));

        b.append("\n== Problems the XML Reader Found, by Files\n\n");
        top(b, cases.stream().flatMap(c -> c.drawing().problems().stream().distinct()));

        b.append("\n== Byte-identical Files\n\n");
        cases.stream().filter(Case::isIdentical).forEach(c -> b.append("* ").append(c.name()).append('\n'));
        return b.toString();
    }

    final Stream<Attribute> attributes(Fate fate) {
        return cases.stream().flatMap(c -> c.drawing().attributes().stream()).filter(a -> a.fate() == fate);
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
