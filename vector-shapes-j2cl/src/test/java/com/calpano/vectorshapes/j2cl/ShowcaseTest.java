package com.calpano.vectorshapes.j2cl;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.google.common.truth.Truth.assertThat;

/** Writes the JVM's output, which {@code showcase.test.js} compares with the JavaScript's. */
class ShowcaseTest {

    @Test
    void writesTheJvmOutput() throws IOException {
        String output = Showcase.render();
        assertThat(output).startsWith("<svg ");
        Files.writeString(Path.of("target", "showcase-jvm.txt"), output);
    }
}
