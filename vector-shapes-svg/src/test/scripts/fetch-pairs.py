#!/usr/bin/env python3
"""Searches GitHub for SVG files that use features, or two features together, which no safe file of the corpus has yet.

Usage: fetch-pairs.py <corpus directory> <minutes>

Needs a logged-in gh. First looks through SUITES, then searches for single features, then for the missing pairs that are
likely to exist, as both features are frequent. Each file that is added has at least MIN_GAIN new pairs, or a new feature.
Searches that GitHub answered are kept in searches.txt in the corpus directory, and are not repeated.
"""
import concurrent.futures, importlib, itertools, pathlib, re, sys, time, urllib.parse

sys.path.insert(0, str(pathlib.Path(__file__).parent))
fetch = importlib.import_module("fetch-corpus")
classify = importlib.import_module("classify-corpus")

# Test suites that their authors made and licensed openly
SUITES = ["linebender/resvg-test-suite"]
MIN_GAIN = 8
MAX_BYTES = 30_000
CANDIDATES = 40
NAMES = [name for name, _, _ in classify.FEATURES]
# Words for the features that cannot be searched by their own name
WORDS = {
    "xml-entity-declaration": "ENTITY DOCTYPE", "xml-doctype": "DOCTYPE", "xml-cdata": "CDATA", "xml-standalone": "standalone",
    "xml-processing-instruction": "xml-stylesheet", "xml-other-encoding": "encoding ISO-8859-1", "xml-prefixed-svg": "xmlns:svg svg:svg svg:rect",
    "xml-lang": "xml:lang", "xml-space": "xml:space preserve", "xml-foreign-element": "rdf:RDF", "root-base-profile": "baseProfile",
    "preserve-aspect-ratio": "preserveAspectRatio", "<svg>-nested": "svg svg x y", "unit-cm": "cm", "unit-in": "8.5in", "unit-mm": "mm",
    "unit-em": "em", "unit-ex": "ex", "unit-pt": "pt", "unit-percent": "50%", "color-rgb": "rgb", "color-rgba": "rgba", "color-hsl": "hsl",
    "color-current": "currentColor", "color-transparent": "transparent", "color-icc": "icc-color", "color-hex-alpha": "ff0000ff",
    "transform-matrix": "matrix", "transform-scale": "scale", "transform-translate": "translate", "transform-rotate": "rotate",
    "transform-skewX": "skewX", "transform-skewY": "skewY", "text-rotate": "text rotate", "text-length": "textLength", "text-path-offset": "startOffset",
    "marker-use": "marker-end", "filter-function": "filter blur", "gradient-focus": "fx fy", "css-variable": "var", "css-@media": "media",
    "css-@keyframes": "keyframes", "css-@font-face": "font-face", "css-@import": "import", "css-@supports": "supports", "css-pseudo-class": "hover",
    "href-data": "data base64", "event-attribute": "onclick", "aria": "aria-label", "required-features": "requiredFeatures",
    "animation-key-times": "keyTimes", "animation-splines": "keySplines", "animation-chained": "begin click", "style-attribute": "style",
}


def word(name):
    """What to search for, or None if a search cannot find the feature."""
    if name in WORDS:
        return WORDS[name]
    if name.startswith("<"):
        return name.strip("<>")
    if re.match(r"xml-|root-|path-|number-|color-|paint-|css-|transform-(list|css|rotate)|data-|rect-|gradient-|xlink|href|filter-use", name):
        return None
    return name


class Search:

    def __init__(self, folder, minutes):
        self.corpus, self.end = fetch.Corpus(folder), time.time() + 60 * minutes
        self.have, self.frequency = set(), [0] * len(NAMES)
        for svg in folder.glob("*.svg"):
            source = classify.Source(svg.read_bytes())
            if not classify.is_risky(svg, source.text):
                self.learn(self.features(source))
        self.seen = set(self.corpus.sources)
        self.searches = folder / "searches.txt"
        self.answered = set(self.searches.read_text("utf-8").splitlines()) if self.searches.exists() else set()

    def features(self, source):
        return [i for i, (_, _, test) in enumerate(classify.FEATURES) if test(source)]

    def learn(self, on):
        self.have.update(itertools.combinations(on, 2))
        for i in on:
            self.frequency[i] += 1

    def look(self, repository, url, path):
        """The bytes and features of a file that could be added, or None."""
        try:
            data = fetch.download(fetch.raw_url(urllib.parse.quote(url, safe=":/%")))
            if len(data) > MAX_BYTES or fetch.refusal(data, self.corpus.hashes):
                return None
            source = classify.Source(data)
            return None if classify.is_risky_source(url, source.text) else (repository, url, path, data, self.features(source))
        except Exception as e:
            print("  skipped:", url[:120], type(e).__name__, file=sys.stderr)
            return None

    def add_best(self, files, limit, found_by):
        """Adds the files with the most new pairs per size, as long as they have enough."""
        files, added = [f for f in files if f], 0
        while files:
            gain = {f[1]: len(set(itertools.combinations(f[4], 2)) - self.have)
                    + MIN_GAIN * sum(self.frequency[i] == 0 for i in f[4]) for f in files}
            files = [f for f in files if gain[f[1]] >= MIN_GAIN and self.corpus.per_repository.get(f[0], 0) < limit]
            if not files:
                break
            best = max(files, key=lambda f: gain[f[1]] / (len(f[3]) + 1000))
            files.remove(best)
            if self.corpus.add(*best[:4], found_by):
                self.learn(best[4])
                added += 1
        return added

    def suite(self, repository):
        commit = fetch.api(f"repos/{repository}/commits/HEAD")["sha"]
        tree = fetch.api(f"repos/{repository}/git/trees/{commit}?recursive=1")["tree"]
        urls = [(f"https://github.com/{repository}/blob/{commit}/{t['path']}", t["path"]) for t in tree if t["path"].endswith(".svg")]
        return self.add_best(self.look_all([(repository, u, p) for u, p in urls if fetch.is_plain(u) and " " not in u]), 10_000, "test suite")

    def look_all(self, places):
        places = [p for p in places if p[1] not in self.seen]
        self.seen.update(p[1] for p in places)
        with concurrent.futures.ThreadPoolExecutor(6) as pool:
            return list(pool.map(lambda p: self.look(*p), places))

    def query(self, words):
        if words in self.answered:
            return
        started = time.time()
        q = urllib.parse.quote(f"{words} extension:svg size:<{MAX_BYTES}")
        answer = fetch.api(f"search/code?per_page=100&q={q}")
        items = (answer or {"items": []})["items"]
        places = [(i["repository"]["full_name"], i["html_url"], i["path"]) for i in items
                  if not i["repository"]["fork"] and fetch.is_plain(i["html_url"]) and not classify.BRAND.search(i["path"])]
        added = self.add_best(self.look_all(places[:CANDIDATES]), fetch.MAX_PER_REPOSITORY, words)
        print(f"{words}: {len(items)} hits, {added} added, {len(self.have)} pairs", file=sys.stderr, flush=True)
        if answer:
            self.answered.add(words)
            with self.searches.open("a", encoding="utf-8") as file:
                file.write(words + "\n")
        time.sleep(max(0, 6.5 - (time.time() - started)))

    def run(self):
        print(f"{len(self.have)} pairs", file=sys.stderr, flush=True)
        for repository in SUITES:
            print(repository, self.suite(repository), "added,", len(self.have), "pairs", file=sys.stderr, flush=True)
        words = {i: w for i, w in enumerate(map(word, NAMES)) if w}
        for i in sorted(words, key=lambda i: self.frequency[i]):
            if time.time() < self.end:
                self.query(words[i])
        tried = set()
        while time.time() < self.end:
            missing = [p for p in itertools.combinations(words, 2) if p not in self.have and p not in tried]
            if not missing:
                break
            a, b = max(missing, key=lambda p: (self.frequency[p[0]] + .3) * (self.frequency[p[1]] + .3))
            tried.add((a, b))
            self.query(f"{words[a]} {words[b]}")


if __name__ == "__main__":
    Search(pathlib.Path(sys.argv[1]), float(sys.argv[2])).run()
