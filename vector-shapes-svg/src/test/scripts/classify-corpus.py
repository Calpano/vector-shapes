#!/usr/bin/env python3
"""Finds out which SVG features each file of a corpus uses, and selects small files that cover them.

Usage: classify-corpus.py <corpus directory> <output directory>

Writes
  features.tsv  a line per feature: name, tab, meaning. The line number is the position in the bits of files.tsv.
  files.tsv     a line per file: name, tab, a 0 or 1 per feature.
  core.tsv      a line per selected file: name, tab, 1, 2 or 3, tab, what it was selected for.

The core has three parts, all without the files that is_risky() finds and those of SUITES:
  1  for each feature the smallest file that uses it
  2  more files, small ones first, until PAIRS of all pairs of features that some file uses together are covered
  3  the files in IDENTICAL
"""
import collections, itertools, pathlib, re, sys
import xml.etree.ElementTree as ElementTree

SVG = "{http://www.w3.org/2000/svg}"
XLINK = "{http://www.w3.org/1999/xlink}"
XML = "{http://www.w3.org/XML/1998/namespace}"
NUMBER = r"[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?"
PAIRS = 0.8
# Repositories whose files stay out of the core, because their SVGs are a test suite of their own
SUITES = ("linebender/resvg-test-suite",)
# Files that the model writes again byte for byte, see CorpusTest
IDENTICAL = {"0253", "0341"}
FEATURES = []


def feature(name, meaning, test):
    FEATURES.append((name, meaning, test))


class Source:
    """An SVG file, taken apart once for all tests."""

    def __init__(self, data):
        self.data = data
        encoding = re.search(rb"^<\?xml[^>]*encoding=[\"']([\w.-]+)", data)
        utf16 = data[:2] in (b"\xfe\xff", b"\xff\xfe")
        self.encoding = "utf-16" if utf16 else encoding[1].decode().lower() if encoding else "utf-8"
        self.text = data.decode(self.encoding, "replace")
        self.markup = re.sub(r"<!--.*?-->|<!\[CDATA\[.*?\]\]>", "", self.text, flags=re.S)
        self.tags = " ".join(re.findall(r"<[\w:][^<>]*>", self.markup))
        self.elements, self.attributes, self.properties = set(), collections.defaultdict(list), collections.defaultdict(list)
        self.foreign_elements = self.foreign_attributes = self.nested_svg = False
        self.css = ""
        root = ElementTree.fromstring(data)
        self.root = root
        self.walk(root, True)
        for name, value in re.findall(r"([\w-]+)\s*:\s*([^;{}]+)(?=[;}])", re.sub(r"/\*.*?\*/", "", self.css, flags=re.S)):
            self.properties[name].append(value.strip())
        self.paths = self.attributes["d"]
        self.transforms = [v for a in ("transform", "gradientTransform", "patternTransform") for v in self.attributes[a]]

    def walk(self, element, is_root=False):
        if not isinstance(element.tag, str):
            return
        if not element.tag.startswith(SVG) and "}" in element.tag:
            self.foreign_elements = True
            return
        tag = element.tag.replace(SVG, "")
        self.nested_svg |= tag == "svg" and not is_root
        self.elements.add(tag)
        if tag == "style":
            self.css += "".join(element.itertext())
        for name, value in element.attrib.items():
            if name.startswith("{") and not name.startswith((XLINK, XML)):
                self.foreign_attributes = True
                continue
            self.attributes[name].append(value)
            self.attributes[f"{tag}/{name}"].append(value)
            self.properties[name].append(value)
            if name == "style":
                for part in value.split(";"):
                    key, colon, v = part.partition(":")
                    if colon:
                        self.properties[key.strip()].append(v.strip())
        for child in element:
            self.walk(child)

    def has(self, *names):
        return any(self.attributes.get(n) for n in names)

    def sets(self, *names):
        return any(self.properties.get(n) for n in names)

    def value(self, names, pattern):
        """Whether one of the attributes or CSS properties has a value that matches as a whole."""
        return any(re.fullmatch(pattern, v.strip(), re.I | re.S) for n in names.split() for v in self.properties.get(n, ()))

    def path(self, pattern):
        return any(re.search(pattern, d) for d in self.paths)


PAINTS = "fill stroke color stop-color flood-color lighting-color"
LENGTHS = "width height x y x1 y1 x2 y2 cx cy r rx ry dx dy font-size stroke-width letter-spacing offset"

# --- XML syntax
feature("xml-declaration", "<?xml ...?>", lambda s: s.text.lstrip("﻿").startswith("<?xml"))
feature("xml-standalone", "standalone in the XML declaration", lambda s: re.match(r"﻿?<\?xml[^>]*standalone", s.text))
feature("xml-bom", "byte order mark", lambda s: s.data[:3] == b"\xef\xbb\xbf" or s.encoding == "utf-16")
feature("xml-other-encoding", "declares another encoding than UTF-8", lambda s: s.encoding != "utf-8")
feature("xml-crlf", "Windows line ends", lambda s: "\r\n" in s.text)
feature("xml-doctype", "<!DOCTYPE>", lambda s: "<!DOCTYPE" in s.markup)
feature("xml-entity-declaration", "<!ENTITY> in the document type", lambda s: "<!ENTITY" in s.markup)
feature("xml-comment", "<!-- -->", lambda s: "<!--" in s.text)
feature("xml-cdata", "<![CDATA[ ]]>", lambda s: "<![CDATA[" in s.text)
feature("xml-processing-instruction", "<?name ...?> other than the XML declaration", lambda s: re.search(r"<\?(?!xml\s)", s.markup))
feature("xml-single-quotes", "attribute value in single quotes", lambda s: re.search(r"\s[\w:-]+\s*=\s*'", s.tags))
feature("xml-entity", "&amp; &lt; &gt; &quot; &apos;", lambda s: re.search(r"&(amp|lt|gt|quot|apos);", s.markup))
feature("xml-character-reference", "&#10; or &#xA;", lambda s: re.search(r"&#x?[0-9a-fA-F]+;", s.markup))
feature("xml-non-ascii", "characters beyond ASCII", lambda s: not s.text.lstrip("﻿").isascii())
feature("xml-empty-pair", "empty element as start and end tag", lambda s: re.search(r"<([\w:]+)(\s[^<>]*)?(?<!/)></\1\s*>", s.markup))
feature("xml-multiline-tag", "line break between attributes", lambda s: re.search(r"<[\w:]+[^<>]*\n[^<>]*=", s.markup))
feature("xml-prefixed-svg", "SVG elements with a namespace prefix", lambda s: re.search(r"<\w+:svg\b", s.markup))
feature("xml-no-namespace", "root without the SVG namespace", lambda s: not s.root.tag.startswith(SVG))
feature("xml-foreign-element", "element of another namespace", lambda s: s.foreign_elements)
feature("xml-foreign-attribute", "attribute of another namespace", lambda s: s.foreign_attributes)
feature("xml-space", "xml:space", lambda s: s.has(XML + "space"))
feature("xml-lang", "xml:lang or lang", lambda s: s.has(XML + "lang", "lang"))
# --- root
feature("root-no-size", "root without width and height", lambda s: not {"width", "height"} & set(s.root.attrib))
feature("root-no-viewbox", "root without viewBox", lambda s: "viewBox" not in s.root.attrib)
feature("root-viewbox-offset", "viewBox that does not start at 0 0", lambda s: not re.match(r"\s*(0(\.0*)?[\s,]+){2}", s.root.get("viewBox", "0 0 ")))
feature("root-version", "version", lambda s: "version" in s.root.attrib)
feature("root-base-profile", "baseProfile", lambda s: "baseProfile" in s.root.attrib)
feature("preserve-aspect-ratio", "preserveAspectRatio", lambda s: s.has("preserveAspectRatio"))
# --- elements
for tag, meaning in {
    "g": "group", "defs": "definitions", "symbol": "symbol", "use": "use", "switch": "switch", "a": "link", "view": "view",
    "title": "title", "desc": "description", "metadata": "metadata", "style": "style sheet", "script": "script",
    "image": "image", "foreignObject": "foreign object",
    "path": "path", "rect": "rectangle", "circle": "circle", "ellipse": "ellipse", "line": "line", "polyline": "polyline",
    "polygon": "polygon", "text": "text", "tspan": "part of a text", "textPath": "text on a path",
    "linearGradient": "linear gradient", "radialGradient": "radial gradient", "pattern": "pattern", "clipPath": "clip path",
    "mask": "mask", "marker": "marker", "filter": "filter",
    "animate": "animation", "set": "animation in one step", "animateTransform": "animated transformation",
    "animateMotion": "motion along a path", "mpath": "path of a motion",
    "font-face": "font", "flowRoot": "flowing text of SVG 1.2 drafts", "meshgradient": "mesh gradient of SVG 2 drafts",
}.items():
    feature(f"<{tag}>", meaning, lambda s, t=tag: t in s.elements)
feature("<svg>-nested", "svg in svg", lambda s: s.nested_svg)
for tag in ("feBlend feColorMatrix feComponentTransfer feComposite feConvolveMatrix feDiffuseLighting feDisplacementMap feDropShadow "
            "feFlood feGaussianBlur feImage feMerge feMorphology feOffset feSpecularLighting feTile feTurbulence").split():
    feature(f"<{tag}>", "filter primitive", lambda s, t=tag: t in s.elements)
# --- shapes
feature("rect-rounded", "rect with rx or ry", lambda s: s.has("rect/rx", "rect/ry"))
for upper, meaning in {"M": "move", "L": "line", "H": "horizontal line", "V": "vertical line", "C": "cubic curve", "S": "smooth cubic curve",
                       "Q": "quadratic curve", "T": "smooth quadratic curve", "A": "arc"}.items():
    feature(f"path-{upper}", f"{meaning}, absolute", lambda s, c=upper: s.path(c))
    feature(f"path-{upper.lower()}", f"{meaning}, relative", lambda s, c=upper.lower(): s.path(c))
feature("path-close", "Z or z", lambda s: s.path("[Zz]"))
feature("path-several-subpaths", "more than one move", lambda s: s.path(r"[Mm][^Mm]+[Mm]"))
feature("path-repeated-command", "command letter left out when it repeats", lambda s: s.path(
    rf"[Ll](\s*,?\s*{NUMBER}){{3}}|[Cc](\s*,?\s*{NUMBER}){{7}}|[Mm](\s*,?\s*{NUMBER}){{3}}|[HhVv](\s*,?\s*{NUMBER}){{2}}|[SsQq](\s*,?\s*{NUMBER}){{5}}"))
feature("path-joined-flags", "arc flags without separators", lambda s: s.path(rf"[Aa](\s*,?\s*{NUMBER}){{3}}[\s,]*[01]([01]|\s*,?\s*[01][-.\d])"))
feature("number-leading-dot", ".5", lambda s: s.path(r"(?<!\d)\.\d"))
feature("number-joined-decimals", "1.5.5 for 1.5 0.5", lambda s: s.path(r"\.\d+\.\d"))
feature("number-exponent", "1e-5", lambda s: s.path(r"\d[eE][-+]?\d"))
# --- units
for unit in "px pt mm cm in em ex".split():
    feature(f"unit-{unit}", f"length in {unit}", lambda s, u=unit: s.value(LENGTHS, rf"{NUMBER}{u}"))
feature("unit-percent", "length in %", lambda s: s.value(LENGTHS, rf"{NUMBER}%"))
# --- colors and paint
feature("color-hex6", "#rrggbb", lambda s: s.value(PAINTS, "#[0-9a-f]{6}"))
feature("color-hex3", "#rgb", lambda s: s.value(PAINTS, "#[0-9a-f]{3}"))
feature("color-hex-alpha", "#rrggbbaa or #rgba", lambda s: s.value(PAINTS, "#([0-9a-f]{8}|[0-9a-f]{4})"))
feature("color-name", "red", lambda s: s.value(PAINTS, "(?!(none|inherit|currentcolor|transparent|freeze|remove|context-.*|initial|unset)$)[a-z]+"))
feature("color-rgb", "rgb()", lambda s: s.value(PAINTS, r"rgb\(.*"))
feature("color-rgba", "rgba()", lambda s: s.value(PAINTS, r"rgba\(.*"))
feature("color-hsl", "hsl() or hsla()", lambda s: s.value(PAINTS, r"hsla?\(.*"))
feature("color-current", "currentColor", lambda s: s.value(PAINTS, "currentcolor"))
feature("color-transparent", "transparent", lambda s: s.value(PAINTS, "transparent"))
feature("color-icc", "icc-color()", lambda s: s.value(PAINTS, r".*icc-color.*"))
feature("paint-none", "none", lambda s: s.value("fill stroke", "none"))
feature("paint-server", "url() as fill or stroke", lambda s: s.value("fill stroke", r"url\(.*"))
feature("paint-fallback", "url() with a color behind it", lambda s: s.value("fill stroke", r"url\([^)]*\)\s*\S+.*"))
for name, meaning in {
    "opacity": "", "fill-opacity": "", "stroke-opacity": "", "stop-opacity": "", "fill-rule": "", "clip-rule": "",
    "stroke-width": "", "stroke-linecap": "", "stroke-linejoin": "", "stroke-miterlimit": "", "stroke-dasharray": "", "stroke-dashoffset": "",
    "vector-effect": "", "paint-order": "", "mix-blend-mode": "", "isolation": "", "enable-background": "",
    "display": "", "visibility": "", "overflow": "", "pointer-events": "", "shape-rendering": "", "text-rendering": "", "image-rendering": "",
    "font-family": "", "font-size": "", "font-weight": "", "font-style": "", "font-variant": "", "text-anchor": "", "text-decoration": "",
    "letter-spacing": "", "word-spacing": "", "dominant-baseline": "", "alignment-baseline": "", "baseline-shift": "", "writing-mode": "",
}.items():
    feature(name, "attribute or CSS property", lambda s, n=name: s.sets(n))
# --- transformations
for name in "translate scale rotate skewX skewY matrix".split():
    feature(f"transform-{name}", f"{name}()", lambda s, n=name: any(re.search(rf"\b{n}\s*\(", t) for t in s.transforms))
feature("transform-rotate-around", "rotate() with a center", lambda s: any(re.search(rf"rotate\(\s*{NUMBER}[\s,]+{NUMBER}", t) for t in s.transforms))
feature("transform-list", "several transformations in one attribute", lambda s: any(t.count("(") > 1 for t in s.transforms))
feature("transform-css", "transform as a CSS property", lambda s: s.value("style", r"(.*;)?\s*transform\s*:.*") or re.search(r"[{;\s]transform\s*:", s.css))
feature("transform-origin", "transform-origin", lambda s: s.sets("transform-origin"))
# --- gradients, patterns, clips, masks, markers, filters
for name in ("gradientUnits gradientTransform spreadMethod patternUnits patternContentUnits patternTransform clipPathUnits maskUnits maskContentUnits "
             "markerUnits orient filterUnits primitiveUnits").split():
    feature(name, "attribute", lambda s, n=name: s.has(n))
feature("gradient-focus", "fx or fy", lambda s: s.has("radialGradient/fx", "radialGradient/fy"))
feature("gradient-inherits", "gradient that refers to another", lambda s: s.has(*(f"{g}Gradient/{h}" for g in ("linear", "radial") for h in ("href", XLINK + "href"))))
feature("clip-path", "clip-path", lambda s: s.sets("clip-path"))
feature("mask", "mask", lambda s: s.sets("mask"))
feature("marker-use", "marker, marker-start, marker-mid or marker-end", lambda s: s.sets("marker", "marker-start", "marker-mid", "marker-end"))
feature("filter-use", "filter", lambda s: s.sets("filter"))
feature("filter-function", "filter with a CSS function", lambda s: s.value("filter", r"(?!url)[\w-]+\(.*"))
# --- text
feature("text-position-list", "x, y, dx or dy with several numbers", lambda s: any(
    re.search(r"\d[\s,]+[-.\d]", v) for t in ("text", "tspan") for a in ("x", "y", "dx", "dy") for v in s.attributes.get(f"{t}/{a}", ())))
feature("text-rotate", "rotate of characters", lambda s: s.has("text/rotate", "tspan/rotate"))
feature("text-length", "textLength", lambda s: s.has("textLength"))
feature("text-path-offset", "startOffset", lambda s: s.has("startOffset"))
# --- CSS, links, scripts, accessibility
feature("style-attribute", "style attribute", lambda s: s.has("style"))
feature("class", "class", lambda s: s.has("class"))
feature("css-variable", "var()", lambda s: "var(--" in s.text)
for rule in "media keyframes font-face import supports".split():
    feature(f"css-@{rule}", f"@{rule}", lambda s, r=rule: re.search(rf"@(-\w+-)?{r}\b", s.css))
feature("css-pseudo-class", ":hover, :root and others", lambda s: re.search(r"[\w.#*]?:(hover|root|first-child|last-child|nth-|focus|not|active)", s.css))
feature("href", "href without xlink", lambda s: s.has("href"))
feature("xlink-href", "xlink:href", lambda s: s.has(XLINK + "href"))
feature("href-data", "data: URI", lambda s: any(v.strip().startswith("data:") for v in s.attributes["href"] + s.attributes[XLINK + "href"]))
feature("event-attribute", "onclick, onload and others", lambda s: any(n.startswith("on") and v for n, v in s.attributes.items()))
feature("data-attribute", "data-*", lambda s: any(n.startswith("data-") and v for n, v in s.attributes.items()))
feature("aria", "role or aria-*", lambda s: any((n == "role" or n.startswith("aria-")) and v for n, v in s.attributes.items()))
feature("required-features", "requiredFeatures, requiredExtensions or systemLanguage", lambda s: s.has("requiredFeatures", "requiredExtensions", "systemLanguage"))
# --- animation
feature("animation-key-times", "keyTimes", lambda s: s.has("keyTimes"))
feature("animation-splines", "keySplines", lambda s: s.has("keySplines"))
feature("animation-chained", "begin with an event or another animation", lambda s: any(re.search(r"[a-zA-Z_][\w-]*\.\w|click|mouse", v) for v in s.attributes["begin"]))

BRAND = re.compile(r"logo|brand|icon|badge|banner|header|avatar|favicon|sponsor|trademark|wordmark|emblem|mascot|social|opengraph|\bog\b|cover|app-?store", re.I)


# Files that show a brand, a character or an illustration of unclear origin, found by looking at the drawings
SEEN = set("""
    0001 0004 0010 0011 0026 0033 0037 0044 0059 0075 0084 0099 0106 0115 0122 0125 0127 0132 0137 0138 0154 0163 0164 0174
    0186 0187 0192 0214 0225 0239 0244 0258 0270 0282 0283 0285 0286 0313 0320 0321 0323 0346 0366 0379 0382 0385 0387 0391
    0416 0426 0429 0440 0441 0450 0454 0455 0460 0471 0482 0485 0494 0498
    0547 0548 0555 0556 0560 0563 0564 0570 0574 0577 0594 0597 0600 0605 0611 0614 0615 0617
    0623 0624 0630 0633 0640 0643 0644 0648 0649 0655 0664 0666 0667 0677 0679 0684 0688 0689
    0692 0694 0695 0699 0700 0705
""".split())


def source_url(svg):
    meta = svg.with_name(svg.name.replace(".svg", ".meta.ddot")).read_text("utf-8")
    return re.search(r"\.\. source \.\. (\S+)", meta)[1]


def is_risky(svg, text):
    """Whether the file may be or contain a brand or the pictures of others, or tells something about a person."""
    return svg.name[:4] in SEEN or is_risky_source(source_url(svg), text)


def is_from_suite(svg):
    return any(f"github.com/{suite}/" in source_url(svg) for suite in SUITES)


def is_risky_source(url, text):
    """The part of is_risky() that needs only the file's URL and text."""
    project, path = re.search(r"github\.com/[^/]+/([^/]+)/blob/[0-9a-f]{40}/(\S+)", url).groups()
    project = project.lower()
    stem = re.sub(r"[^a-z0-9]", "", pathlib.PurePosixPath(path).stem.lower())
    # copies of the W3C's test suite, which has a license of its own
    if re.search(r"w3\.org/Graphics/SVG/(Test|WG)|SVGTestCase|-[tbf]\.svg$", text + path):
        return True
    named_after_project = len(stem) > 2 and stem in re.sub(r"[^a-z0-9]", "", project)
    return bool(named_after_project or BRAND.search(path)
                or BRAND.search(" ".join(re.findall(r"<(?:\w+:)?title[^>]*>([^<]*)", text)))
                or re.search(r"data:image/(png|jpe?g|gif|webp)|data:[\w/-]*font|/home/|/Users/|[A-Z]:\\|[\w.]+@[\w-]+\.\w{2,}", text))


def select(used, sizes):
    """The files of the core with their part and reason."""
    smallest = {}
    for file in sorted(used, key=lambda f: (sizes[f], f)):
        for i in used[file]:
            smallest.setdefault(i, file)
    core = {}
    for i, file in sorted(smallest.items()):
        core.setdefault(file, (1, []))[1].append(FEATURES[i][0])
    pairs = {file: set(itertools.combinations(sorted(on), 2)) for file, on in used.items()}
    missing = set().union(*pairs.values())
    allowed = len(missing) * (1 - PAIRS)
    missing -= set().union(*(pairs[f] for f in core))
    while len(missing) > allowed:
        # the constant keeps tiny files with a single new pair from winning
        file = max(sorted(used), key=lambda f: len(pairs[f] & missing) / (sizes[f] + 2000))
        core[file] = (2, [f"{len(pairs[file] & missing)} pairs"])
        missing -= pairs[file]
    for file in used:
        if file[:4] in IDENTICAL:
            core.setdefault(file, (3, ["byte-identical"]))
    return core


def main():
    corpus, out = map(pathlib.Path, sys.argv[1:3])
    used, safe, sizes = {}, {}, {}
    for svg in sorted(corpus.glob("*.svg")):
        source = Source(svg.read_bytes())
        used[svg.name] = {i for i, (_, _, test) in enumerate(FEATURES) if test(source)}
        sizes[svg.name] = len(source.data)
        if not is_risky(svg, source.text):
            safe[svg.name] = used[svg.name]
    core = select({f: on for f, on in safe.items() if not is_from_suite(corpus / f)}, sizes)
    out.mkdir(parents=True, exist_ok=True)

    def write(name, rows):
        (out / name).write_text("".join("\t".join(map(str, row)) + "\n" for row in rows), "utf-8")
    write("features.tsv", ((name, meaning) for name, meaning, _ in FEATURES))
    write("files.tsv", ((f, "".join("01"[i in on] for i in range(len(FEATURES)))) for f, on in used.items()))
    write("core.tsv", ((f, part, " ".join(why)) for f, (part, why) in sorted(core.items())))
    found, covered = set().union(*used.values()), set().union(*safe.values())
    print(f"{len(used)} files, {len(safe)} of them not risky, {len(FEATURES)} features")
    print(f"core: {len(core)} files, {sum(part == 1 for part, _ in core.values())} for single features, "
          f"{sum(sizes[f] for f in core)} bytes, {len(covered)} features")
    print("only in risky files:", *(FEATURES[i][0] for i in sorted(found - covered)))
    print("in no file:", *(name for i, (name, _, _) in enumerate(FEATURES) if i not in found))


if __name__ == "__main__":
    main()
