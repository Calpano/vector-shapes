package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * An sRGB color: components 0 to 255, alpha from 0, transparent, to 1, opaque. The constants are the names of CSS.
 * Opaque colors are written as {@code #rrggbb}, which every SVG viewer reads, others as {@code rgba(r,g,b,a)}.
 */
public record SvgColor(int red, int green, int blue, double alpha) implements IColor {

    public static final SvgColor TRANSPARENT = new SvgColor(0, 0, 0, 0);
    public static final SvgColor ALICEBLUE = new SvgColor(240, 248, 255);
    public static final SvgColor ANTIQUEWHITE = new SvgColor(250, 235, 215);
    public static final SvgColor AQUA = new SvgColor(0, 255, 255);
    public static final SvgColor AQUAMARINE = new SvgColor(127, 255, 212);
    public static final SvgColor AZURE = new SvgColor(240, 255, 255);
    public static final SvgColor BEIGE = new SvgColor(245, 245, 220);
    public static final SvgColor BISQUE = new SvgColor(255, 228, 196);
    public static final SvgColor BLACK = new SvgColor(0, 0, 0);
    public static final SvgColor BLANCHEDALMOND = new SvgColor(255, 235, 205);
    public static final SvgColor BLUE = new SvgColor(0, 0, 255);
    public static final SvgColor BLUEVIOLET = new SvgColor(138, 43, 226);
    public static final SvgColor BROWN = new SvgColor(165, 42, 42);
    public static final SvgColor BURLYWOOD = new SvgColor(222, 184, 135);
    public static final SvgColor CADETBLUE = new SvgColor(95, 158, 160);
    public static final SvgColor CHARTREUSE = new SvgColor(127, 255, 0);
    public static final SvgColor CHOCOLATE = new SvgColor(210, 105, 30);
    public static final SvgColor CORAL = new SvgColor(255, 127, 80);
    public static final SvgColor CORNFLOWERBLUE = new SvgColor(100, 149, 237);
    public static final SvgColor CORNSILK = new SvgColor(255, 248, 220);
    public static final SvgColor CRIMSON = new SvgColor(220, 20, 60);
    public static final SvgColor CYAN = new SvgColor(0, 255, 255);
    public static final SvgColor DARKBLUE = new SvgColor(0, 0, 139);
    public static final SvgColor DARKCYAN = new SvgColor(0, 139, 139);
    public static final SvgColor DARKGOLDENROD = new SvgColor(184, 134, 11);
    public static final SvgColor DARKGRAY = new SvgColor(169, 169, 169);
    public static final SvgColor DARKGREEN = new SvgColor(0, 100, 0);
    public static final SvgColor DARKGREY = new SvgColor(169, 169, 169);
    public static final SvgColor DARKKHAKI = new SvgColor(189, 183, 107);
    public static final SvgColor DARKMAGENTA = new SvgColor(139, 0, 139);
    public static final SvgColor DARKOLIVEGREEN = new SvgColor(85, 107, 47);
    public static final SvgColor DARKORANGE = new SvgColor(255, 140, 0);
    public static final SvgColor DARKORCHID = new SvgColor(153, 50, 204);
    public static final SvgColor DARKRED = new SvgColor(139, 0, 0);
    public static final SvgColor DARKSALMON = new SvgColor(233, 150, 122);
    public static final SvgColor DARKSEAGREEN = new SvgColor(143, 188, 143);
    public static final SvgColor DARKSLATEBLUE = new SvgColor(72, 61, 139);
    public static final SvgColor DARKSLATEGRAY = new SvgColor(47, 79, 79);
    public static final SvgColor DARKSLATEGREY = new SvgColor(47, 79, 79);
    public static final SvgColor DARKTURQUOISE = new SvgColor(0, 206, 209);
    public static final SvgColor DARKVIOLET = new SvgColor(148, 0, 211);
    public static final SvgColor DEEPPINK = new SvgColor(255, 20, 147);
    public static final SvgColor DEEPSKYBLUE = new SvgColor(0, 191, 255);
    public static final SvgColor DIMGRAY = new SvgColor(105, 105, 105);
    public static final SvgColor DIMGREY = new SvgColor(105, 105, 105);
    public static final SvgColor DODGERBLUE = new SvgColor(30, 144, 255);
    public static final SvgColor FIREBRICK = new SvgColor(178, 34, 34);
    public static final SvgColor FLORALWHITE = new SvgColor(255, 250, 240);
    public static final SvgColor FORESTGREEN = new SvgColor(34, 139, 34);
    public static final SvgColor FUCHSIA = new SvgColor(255, 0, 255);
    public static final SvgColor GAINSBORO = new SvgColor(220, 220, 220);
    public static final SvgColor GHOSTWHITE = new SvgColor(248, 248, 255);
    public static final SvgColor GOLD = new SvgColor(255, 215, 0);
    public static final SvgColor GOLDENROD = new SvgColor(218, 165, 32);
    public static final SvgColor GRAY = new SvgColor(128, 128, 128);
    public static final SvgColor GREEN = new SvgColor(0, 128, 0);
    public static final SvgColor GREENYELLOW = new SvgColor(173, 255, 47);
    public static final SvgColor GREY = new SvgColor(128, 128, 128);
    public static final SvgColor HONEYDEW = new SvgColor(240, 255, 240);
    public static final SvgColor HOTPINK = new SvgColor(255, 105, 180);
    public static final SvgColor INDIANRED = new SvgColor(205, 92, 92);
    public static final SvgColor INDIGO = new SvgColor(75, 0, 130);
    public static final SvgColor IVORY = new SvgColor(255, 255, 240);
    public static final SvgColor KHAKI = new SvgColor(240, 230, 140);
    public static final SvgColor LAVENDER = new SvgColor(230, 230, 250);
    public static final SvgColor LAVENDERBLUSH = new SvgColor(255, 240, 245);
    public static final SvgColor LAWNGREEN = new SvgColor(124, 252, 0);
    public static final SvgColor LEMONCHIFFON = new SvgColor(255, 250, 205);
    public static final SvgColor LIGHTBLUE = new SvgColor(173, 216, 230);
    public static final SvgColor LIGHTCORAL = new SvgColor(240, 128, 128);
    public static final SvgColor LIGHTCYAN = new SvgColor(224, 255, 255);
    public static final SvgColor LIGHTGOLDENRODYELLOW = new SvgColor(250, 250, 210);
    public static final SvgColor LIGHTGRAY = new SvgColor(211, 211, 211);
    public static final SvgColor LIGHTGREEN = new SvgColor(144, 238, 144);
    public static final SvgColor LIGHTGREY = new SvgColor(211, 211, 211);
    public static final SvgColor LIGHTPINK = new SvgColor(255, 182, 193);
    public static final SvgColor LIGHTSALMON = new SvgColor(255, 160, 122);
    public static final SvgColor LIGHTSEAGREEN = new SvgColor(32, 178, 170);
    public static final SvgColor LIGHTSKYBLUE = new SvgColor(135, 206, 250);
    public static final SvgColor LIGHTSLATEGRAY = new SvgColor(119, 136, 153);
    public static final SvgColor LIGHTSLATEGREY = new SvgColor(119, 136, 153);
    public static final SvgColor LIGHTSTEELBLUE = new SvgColor(176, 196, 222);
    public static final SvgColor LIGHTYELLOW = new SvgColor(255, 255, 224);
    public static final SvgColor LIME = new SvgColor(0, 255, 0);
    public static final SvgColor LIMEGREEN = new SvgColor(50, 205, 50);
    public static final SvgColor LINEN = new SvgColor(250, 240, 230);
    public static final SvgColor MAGENTA = new SvgColor(255, 0, 255);
    public static final SvgColor MAROON = new SvgColor(128, 0, 0);
    public static final SvgColor MEDIUMAQUAMARINE = new SvgColor(102, 205, 170);
    public static final SvgColor MEDIUMBLUE = new SvgColor(0, 0, 205);
    public static final SvgColor MEDIUMORCHID = new SvgColor(186, 85, 211);
    public static final SvgColor MEDIUMPURPLE = new SvgColor(147, 112, 219);
    public static final SvgColor MEDIUMSEAGREEN = new SvgColor(60, 179, 113);
    public static final SvgColor MEDIUMSLATEBLUE = new SvgColor(123, 104, 238);
    public static final SvgColor MEDIUMSPRINGGREEN = new SvgColor(0, 250, 154);
    public static final SvgColor MEDIUMTURQUOISE = new SvgColor(72, 209, 204);
    public static final SvgColor MEDIUMVIOLETRED = new SvgColor(199, 21, 133);
    public static final SvgColor MIDNIGHTBLUE = new SvgColor(25, 25, 112);
    public static final SvgColor MINTCREAM = new SvgColor(245, 255, 250);
    public static final SvgColor MISTYROSE = new SvgColor(255, 228, 225);
    public static final SvgColor MOCCASIN = new SvgColor(255, 228, 181);
    public static final SvgColor NAVAJOWHITE = new SvgColor(255, 222, 173);
    public static final SvgColor NAVY = new SvgColor(0, 0, 128);
    public static final SvgColor OLDLACE = new SvgColor(253, 245, 230);
    public static final SvgColor OLIVE = new SvgColor(128, 128, 0);
    public static final SvgColor OLIVEDRAB = new SvgColor(107, 142, 35);
    public static final SvgColor ORANGE = new SvgColor(255, 165, 0);
    public static final SvgColor ORANGERED = new SvgColor(255, 69, 0);
    public static final SvgColor ORCHID = new SvgColor(218, 112, 214);
    public static final SvgColor PALEGOLDENROD = new SvgColor(238, 232, 170);
    public static final SvgColor PALEGREEN = new SvgColor(152, 251, 152);
    public static final SvgColor PALETURQUOISE = new SvgColor(175, 238, 238);
    public static final SvgColor PALEVIOLETRED = new SvgColor(219, 112, 147);
    public static final SvgColor PAPAYAWHIP = new SvgColor(255, 239, 213);
    public static final SvgColor PEACHPUFF = new SvgColor(255, 218, 185);
    public static final SvgColor PERU = new SvgColor(205, 133, 63);
    public static final SvgColor PINK = new SvgColor(255, 192, 203);
    public static final SvgColor PLUM = new SvgColor(221, 160, 221);
    public static final SvgColor POWDERBLUE = new SvgColor(176, 224, 230);
    public static final SvgColor PURPLE = new SvgColor(128, 0, 128);
    public static final SvgColor REBECCAPURPLE = new SvgColor(102, 51, 153);
    public static final SvgColor RED = new SvgColor(255, 0, 0);
    public static final SvgColor ROSYBROWN = new SvgColor(188, 143, 143);
    public static final SvgColor ROYALBLUE = new SvgColor(65, 105, 225);
    public static final SvgColor SADDLEBROWN = new SvgColor(139, 69, 19);
    public static final SvgColor SALMON = new SvgColor(250, 128, 114);
    public static final SvgColor SANDYBROWN = new SvgColor(244, 164, 96);
    public static final SvgColor SEAGREEN = new SvgColor(46, 139, 87);
    public static final SvgColor SEASHELL = new SvgColor(255, 245, 238);
    public static final SvgColor SIENNA = new SvgColor(160, 82, 45);
    public static final SvgColor SILVER = new SvgColor(192, 192, 192);
    public static final SvgColor SKYBLUE = new SvgColor(135, 206, 235);
    public static final SvgColor SLATEBLUE = new SvgColor(106, 90, 205);
    public static final SvgColor SLATEGRAY = new SvgColor(112, 128, 144);
    public static final SvgColor SLATEGREY = new SvgColor(112, 128, 144);
    public static final SvgColor SNOW = new SvgColor(255, 250, 250);
    public static final SvgColor SPRINGGREEN = new SvgColor(0, 255, 127);
    public static final SvgColor STEELBLUE = new SvgColor(70, 130, 180);
    public static final SvgColor TAN = new SvgColor(210, 180, 140);
    public static final SvgColor TEAL = new SvgColor(0, 128, 128);
    public static final SvgColor THISTLE = new SvgColor(216, 191, 216);
    public static final SvgColor TOMATO = new SvgColor(255, 99, 71);
    public static final SvgColor TURQUOISE = new SvgColor(64, 224, 208);
    public static final SvgColor VIOLET = new SvgColor(238, 130, 238);
    public static final SvgColor WHEAT = new SvgColor(245, 222, 179);
    public static final SvgColor WHITE = new SvgColor(255, 255, 255);
    public static final SvgColor WHITESMOKE = new SvgColor(245, 245, 245);
    public static final SvgColor YELLOW = new SvgColor(255, 255, 0);
    public static final SvgColor YELLOWGREEN = new SvgColor(154, 205, 50);

    private static final String HEX = "0123456789abcdef";

    /**
     * Refuses components outside 0 to 255, and alpha outside 0 to 1.
     *
     * @throws IllegalArgumentException if one is
     */
    public SvgColor {
        if (red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255) {
            throw new IllegalArgumentException("color components must be 0 to 255: " + red + ", " + green + ", " + blue);
        }
        if (!(alpha >= 0 && alpha <= 1)) {
            throw new IllegalArgumentException("alpha must be 0 to 1: " + alpha);
        }
    }

    /**
     * An opaque color.
     *
     * @throws IllegalArgumentException if a component is outside 0 to 255
     */
    public SvgColor(int red, int green, int blue) throws IllegalArgumentException {
        this(red, green, blue, 1);
    }

    /**
     * An opaque color by hue in degrees, and saturation and lightness from 0 to 1.
     *
     * @throws IllegalArgumentException if saturation or lightness is outside 0 to 1, or hue is not finite
     */
    public static SvgColor hsl(double hue, double saturation, double lightness) throws IllegalArgumentException {
        if (!(saturation >= 0 && saturation <= 1 && lightness >= 0 && lightness <= 1)) {
            throw new IllegalArgumentException("saturation and lightness must be 0 to 1: " + saturation + ", " + lightness);
        }
        double sector = NumberFormat.check(hue) % 360 / 30 + 12;
        double spread = saturation * Math.min(lightness, 1 - lightness);
        return new SvgColor(hslComponent(sector, spread, lightness), hslComponent(sector + 8, spread, lightness),
                hslComponent(sector + 4, spread, lightness));
    }

    private static int hslComponent(double sector, double spread, double lightness) {
        double k = sector % 12;
        return toByte(lightness - spread * Math.max(-1, Math.min(Math.min(k - 3, 9 - k), 1)));
    }

    private static int toByte(double fraction) {
        return round(fraction * 255);
    }

    /** Rounds to an int; what is far out of range stays out of range. */
    private static int round(double component) {
        return (int) Math.round(Math.max(-1, Math.min(256, component)));
    }

    /** This color with another alpha, 0 to 1. */
    public SvgColor withAlpha(double value) {
        return new SvgColor(red, green, blue, value);
    }

    /**
     * Reads {@code #rgb}, {@code #rgba}, {@code #rrggbb}, {@code #rrggbbaa}, {@code rgb()} and {@code hsl()} with or
     * without alpha, {@code transparent}, or one of the names of CSS. As in CSS, {@code rgb()} with commas must not mix
     * numbers and percentages.
     *
     * @throws IllegalArgumentException if it is none of these, or a component is out of range
     */
    public static SvgColor of(String text) throws IllegalArgumentException {
        String color = text.trim().toLowerCase(Locale.ROOT);
        SvgColor result;
        if (color.startsWith("#")) {
            result = ofHex(color);
        } else if (color.endsWith(")")) {
            result = ofFunction(color);
        } else {
            result = ofName(color);
        }
        if (result == null) {
            throw new IllegalArgumentException("not a color: " + text);
        }
        return result;
    }

    private static SvgColor ofHex(String color) {
        int length = color.length() - 1;
        if (length != 3 && length != 4 && length != 6 && length != 8) {
            return null;
        }
        boolean brief = length < 6;
        int[] components = {0, 0, 0, 255};
        for (int i = 0; i < (brief ? length : length / 2); i++) {
            int high = HEX.indexOf(color.charAt(brief ? i + 1 : 2 * i + 1));
            int low = HEX.indexOf(color.charAt(brief ? i + 1 : 2 * i + 2));
            if (high < 0 || low < 0) {
                return null;
            }
            components[i] = high * 16 + low;
        }
        return new SvgColor(components[0], components[1], components[2], components[3] / 255.0);
    }

    private static SvgColor ofFunction(String color) {
        int open = color.indexOf('(');
        if (open < 0) {
            return null;
        }
        String function = color.substring(0, open);
        List<String> arguments = new ArrayList<>();
        String inner = color.substring(open + 1, color.length() - 1);
        for (String argument : inner.replace(',', ' ').replace('/', ' ').split(" ")) {
            if (!argument.isEmpty()) {
                arguments.add(argument);
            }
        }
        if (arguments.size() != 3 && arguments.size() != 4) {
            return null;
        }
        double alpha = arguments.size() == 3 ? 1 : fraction(arguments.get(3));
        if (function.equals("rgb") || function.equals("rgba")) {
            boolean percent = arguments.get(0).endsWith("%");
            boolean mixed = percent != arguments.get(1).endsWith("%") || percent != arguments.get(2).endsWith("%");
            if (mixed && inner.indexOf(',') >= 0) {
                return null;
            }
            return new SvgColor(component(arguments.get(0)), component(arguments.get(1)), component(arguments.get(2)),
                    alpha);
        }
        if (function.equals("hsl") || function.equals("hsla")) {
            String hue = arguments.get(0);
            double degrees = number(hue.endsWith("deg") ? hue.substring(0, hue.length() - 3) : hue);
            if (!arguments.get(1).endsWith("%") || !arguments.get(2).endsWith("%")) {
                return null;
            }
            return hsl(degrees, fraction(arguments.get(1)), fraction(arguments.get(2))).withAlpha(alpha);
        }
        return null;
    }

    private static int component(String text) {
        return text.endsWith("%") ? toByte(fraction(text)) : round(number(text));
    }

    private static double fraction(String text) {
        return text.endsWith("%") ? number(text.substring(0, text.length() - 1)) / 100 : number(text);
    }

    private static double number(String text) {
        return NumberFormat.check(Double.parseDouble(text));
    }

    private static SvgColor ofName(String name) {
        switch (name) {
            case "transparent": return TRANSPARENT;
            case "aliceblue": return ALICEBLUE;
            case "antiquewhite": return ANTIQUEWHITE;
            case "aqua": return AQUA;
            case "aquamarine": return AQUAMARINE;
            case "azure": return AZURE;
            case "beige": return BEIGE;
            case "bisque": return BISQUE;
            case "black": return BLACK;
            case "blanchedalmond": return BLANCHEDALMOND;
            case "blue": return BLUE;
            case "blueviolet": return BLUEVIOLET;
            case "brown": return BROWN;
            case "burlywood": return BURLYWOOD;
            case "cadetblue": return CADETBLUE;
            case "chartreuse": return CHARTREUSE;
            case "chocolate": return CHOCOLATE;
            case "coral": return CORAL;
            case "cornflowerblue": return CORNFLOWERBLUE;
            case "cornsilk": return CORNSILK;
            case "crimson": return CRIMSON;
            case "cyan": return CYAN;
            case "darkblue": return DARKBLUE;
            case "darkcyan": return DARKCYAN;
            case "darkgoldenrod": return DARKGOLDENROD;
            case "darkgray": return DARKGRAY;
            case "darkgreen": return DARKGREEN;
            case "darkgrey": return DARKGREY;
            case "darkkhaki": return DARKKHAKI;
            case "darkmagenta": return DARKMAGENTA;
            case "darkolivegreen": return DARKOLIVEGREEN;
            case "darkorange": return DARKORANGE;
            case "darkorchid": return DARKORCHID;
            case "darkred": return DARKRED;
            case "darksalmon": return DARKSALMON;
            case "darkseagreen": return DARKSEAGREEN;
            case "darkslateblue": return DARKSLATEBLUE;
            case "darkslategray": return DARKSLATEGRAY;
            case "darkslategrey": return DARKSLATEGREY;
            case "darkturquoise": return DARKTURQUOISE;
            case "darkviolet": return DARKVIOLET;
            case "deeppink": return DEEPPINK;
            case "deepskyblue": return DEEPSKYBLUE;
            case "dimgray": return DIMGRAY;
            case "dimgrey": return DIMGREY;
            case "dodgerblue": return DODGERBLUE;
            case "firebrick": return FIREBRICK;
            case "floralwhite": return FLORALWHITE;
            case "forestgreen": return FORESTGREEN;
            case "fuchsia": return FUCHSIA;
            case "gainsboro": return GAINSBORO;
            case "ghostwhite": return GHOSTWHITE;
            case "gold": return GOLD;
            case "goldenrod": return GOLDENROD;
            case "gray": return GRAY;
            case "green": return GREEN;
            case "greenyellow": return GREENYELLOW;
            case "grey": return GREY;
            case "honeydew": return HONEYDEW;
            case "hotpink": return HOTPINK;
            case "indianred": return INDIANRED;
            case "indigo": return INDIGO;
            case "ivory": return IVORY;
            case "khaki": return KHAKI;
            case "lavender": return LAVENDER;
            case "lavenderblush": return LAVENDERBLUSH;
            case "lawngreen": return LAWNGREEN;
            case "lemonchiffon": return LEMONCHIFFON;
            case "lightblue": return LIGHTBLUE;
            case "lightcoral": return LIGHTCORAL;
            case "lightcyan": return LIGHTCYAN;
            case "lightgoldenrodyellow": return LIGHTGOLDENRODYELLOW;
            case "lightgray": return LIGHTGRAY;
            case "lightgreen": return LIGHTGREEN;
            case "lightgrey": return LIGHTGREY;
            case "lightpink": return LIGHTPINK;
            case "lightsalmon": return LIGHTSALMON;
            case "lightseagreen": return LIGHTSEAGREEN;
            case "lightskyblue": return LIGHTSKYBLUE;
            case "lightslategray": return LIGHTSLATEGRAY;
            case "lightslategrey": return LIGHTSLATEGREY;
            case "lightsteelblue": return LIGHTSTEELBLUE;
            case "lightyellow": return LIGHTYELLOW;
            case "lime": return LIME;
            case "limegreen": return LIMEGREEN;
            case "linen": return LINEN;
            case "magenta": return MAGENTA;
            case "maroon": return MAROON;
            case "mediumaquamarine": return MEDIUMAQUAMARINE;
            case "mediumblue": return MEDIUMBLUE;
            case "mediumorchid": return MEDIUMORCHID;
            case "mediumpurple": return MEDIUMPURPLE;
            case "mediumseagreen": return MEDIUMSEAGREEN;
            case "mediumslateblue": return MEDIUMSLATEBLUE;
            case "mediumspringgreen": return MEDIUMSPRINGGREEN;
            case "mediumturquoise": return MEDIUMTURQUOISE;
            case "mediumvioletred": return MEDIUMVIOLETRED;
            case "midnightblue": return MIDNIGHTBLUE;
            case "mintcream": return MINTCREAM;
            case "mistyrose": return MISTYROSE;
            case "moccasin": return MOCCASIN;
            case "navajowhite": return NAVAJOWHITE;
            case "navy": return NAVY;
            case "oldlace": return OLDLACE;
            case "olive": return OLIVE;
            case "olivedrab": return OLIVEDRAB;
            case "orange": return ORANGE;
            case "orangered": return ORANGERED;
            case "orchid": return ORCHID;
            case "palegoldenrod": return PALEGOLDENROD;
            case "palegreen": return PALEGREEN;
            case "paleturquoise": return PALETURQUOISE;
            case "palevioletred": return PALEVIOLETRED;
            case "papayawhip": return PAPAYAWHIP;
            case "peachpuff": return PEACHPUFF;
            case "peru": return PERU;
            case "pink": return PINK;
            case "plum": return PLUM;
            case "powderblue": return POWDERBLUE;
            case "purple": return PURPLE;
            case "rebeccapurple": return REBECCAPURPLE;
            case "red": return RED;
            case "rosybrown": return ROSYBROWN;
            case "royalblue": return ROYALBLUE;
            case "saddlebrown": return SADDLEBROWN;
            case "salmon": return SALMON;
            case "sandybrown": return SANDYBROWN;
            case "seagreen": return SEAGREEN;
            case "seashell": return SEASHELL;
            case "sienna": return SIENNA;
            case "silver": return SILVER;
            case "skyblue": return SKYBLUE;
            case "slateblue": return SLATEBLUE;
            case "slategray": return SLATEGRAY;
            case "slategrey": return SLATEGREY;
            case "snow": return SNOW;
            case "springgreen": return SPRINGGREEN;
            case "steelblue": return STEELBLUE;
            case "tan": return TAN;
            case "teal": return TEAL;
            case "thistle": return THISTLE;
            case "tomato": return TOMATO;
            case "turquoise": return TURQUOISE;
            case "violet": return VIOLET;
            case "wheat": return WHEAT;
            case "white": return WHITE;
            case "whitesmoke": return WHITESMOKE;
            case "yellow": return YELLOW;
            case "yellowgreen": return YELLOWGREEN;
            default: return null;
        }
    }

    /** As {@code #rrggbb}, without alpha. */
    public String hex() {
        StringBuilder b = new StringBuilder("#");
        for (int component : new int[] {red, green, blue}) {
            b.append(HEX.charAt(component / 16)).append(HEX.charAt(component % 16));
        }
        return b.toString();
    }

    @Override
    public String toSvg(NumberFormat format) {
        return alpha == 1 ? hex() : "rgba(" + red + "," + green + "," + blue + "," + format.format(alpha) + ")";
    }
}
