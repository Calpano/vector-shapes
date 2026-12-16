package com.calpano.vectorshapes;

import com.thaiopensource.util.PropertyMapBuilder;
import com.thaiopensource.validate.ValidateProperty;
import com.thaiopensource.validate.ValidationDriver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/** A RelaxNG schema of W3C. */
final class Schema {

    private final List<String> errors = new ArrayList<>();
    private final ValidationDriver driver;
    private final boolean tiny;

    /** SVG Tiny 1.2. */
    static Schema tiny12() throws IOException, SAXException {
        return new Schema("/rng/Tiny-1.2.rng");
    }

    /** SVG 1.1. */
    static Schema svg11() throws IOException, SAXException {
        return new Schema("/rng11/rng/svg11.rng");
    }

    private Schema(String resource) throws IOException, SAXException {
        PropertyMapBuilder properties = new PropertyMapBuilder();
        properties.put(ValidateProperty.ERROR_HANDLER, new ErrorHandler() {
            @Override
            public void warning(SAXParseException e) {
                errors.add(e.getMessage());
            }

            @Override
            public void error(SAXParseException e) {
                errors.add(e.getMessage());
            }

            @Override
            public void fatalError(SAXParseException e) {
                errors.add(e.getMessage());
            }
        });
        tiny = resource.contains("Tiny");
        driver = new ValidationDriver(properties.toPropertyMap());
        String url = Schema.class.getResource(resource).toString();
        if (!driver.loadSchema(new InputSource(url))) {
            throw new AssertionError("schema not loaded: " + errors);
        }
        errors.clear();
    }

    boolean isTiny() {
        return tiny;
    }

    /** The violations in a document; empty if it is valid. */
    List<String> validate(String svg) throws IOException, SAXException {
        errors.clear();
        driver.validate(new InputSource(new StringReader(svg)));
        return List.copyOf(errors);
    }
}
