package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.value.SvgPathCommand.Type;

import java.util.ArrayList;
import java.util.List;

/** Reads path data by the grammar of SVG, from left to right. */
final class SvgPathParser {

    private final String text;
    private int at;

    SvgPathParser(String text) {
        this.text = text;
    }

    /** Appends all commands; a command whose letter was left out gets one. */
    void readInto(List<SvgPathCommand> commands) throws IllegalArgumentException {
        skipSpace();
        while (at < text.length()) {
            char letter = text.charAt(at);
            Type type = type(letter);
            if (commands.isEmpty() && type != Type.MOVE) {
                throw malformed("a move");
            }
            at++;
            skipSpace();
            boolean relative = letter >= 'a';
            commands.add(command(type, relative));
            while (type != Type.CLOSE && hasArgument()) {
                type = type == Type.MOVE ? Type.LINE : type;
                commands.add(command(type, relative));
            }
        }
    }

    private Type type(char letter) {
        for (Type type : Type.values()) {
            char upper = type.letter().charAt(0);
            if (letter == upper || letter == upper + ('a' - 'A')) {
                return type;
            }
        }
        throw malformed("a command");
    }

    private SvgPathCommand command(Type type, boolean relative) {
        List<Double> arguments = new ArrayList<>();
        for (int i = 0; i < type.argumentCount(); i++) {
            if (i > 0) {
                skipSeparator();
            }
            arguments.add(type == Type.ARC && (i == 3 || i == 4) ? flag() : number());
        }
        skipSpace();
        return new SvgPathCommand(type, relative, arguments);
    }

    /** Whether the last command goes on with more arguments. Skips the comma before them. */
    private boolean hasArgument() {
        if (at < text.length() && text.charAt(at) == ',') {
            at++;
            skipSpace();
            return true;
        }
        return at < text.length() && "+-.0123456789".indexOf(text.charAt(at)) >= 0;
    }

    /** One digit, which may have no space after it. */
    private double flag() {
        if (at < text.length() && (text.charAt(at) == '0' || text.charAt(at) == '1')) {
            return text.charAt(at++) - '0';
        }
        throw malformed("a flag, 0 or 1");
    }

    private double number() {
        int start = at;
        skipSign();
        int digits = skipDigits();
        if (at < text.length() && text.charAt(at) == '.') {
            at++;
            digits += skipDigits();
        }
        if (digits == 0) {
            at = start;
            throw malformed("a number");
        }
        int end = at;
        if (at < text.length() && (text.charAt(at) == 'e' || text.charAt(at) == 'E')) {
            at++;
            skipSign();
            at = skipDigits() == 0 ? end : at;
        }
        return Double.parseDouble(text.substring(start, at));
    }

    private void skipSign() {
        if (at < text.length() && (text.charAt(at) == '-' || text.charAt(at) == '+')) {
            at++;
        }
    }

    private int skipDigits() {
        int start = at;
        while (at < text.length() && text.charAt(at) >= '0' && text.charAt(at) <= '9') {
            at++;
        }
        return at - start;
    }

    private void skipSeparator() {
        skipSpace();
        if (at < text.length() && text.charAt(at) == ',') {
            at++;
            skipSpace();
        }
    }

    private void skipSpace() {
        while (at < text.length() && " \t\n\r\f".indexOf(text.charAt(at)) >= 0) {
            at++;
        }
    }

    private IllegalArgumentException malformed(String expected) {
        return new IllegalArgumentException("path data needs " + expected + " at index " + at + ": " + text);
    }
}
