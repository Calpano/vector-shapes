#!/usr/bin/env python3
"""Downloads SVG files from openly licensed GitHub repositories.

Each foo.svg gets a foo.meta.ddot, a foo.license.txt with the license text of its repository at the same commit,
and a foo.notice.txt if the license is Apache-2.0 and the repository has a NOTICE.

Usage: fetch-corpus.py <corpus directory> [count]

Needs a logged-in gh. Continues a corpus that is already there: existing files are never changed, missing license texts are added.
A file is taken if its repository has one of LICENSES, it is well-formed XML with an svg root, it is new,
and its text says nothing about a license or rights of its own.
"""
import base64, datetime, hashlib, json, pathlib, re, subprocess, sys, time
import urllib.parse, urllib.request
import xml.etree.ElementTree as ElementTree

LICENSES = {"MIT", "MIT-0", "Apache-2.0", "BSD-2-Clause", "BSD-3-Clause", "ISC", "0BSD", "Zlib", "BSL-1.0",
            "CC0-1.0", "CC-BY-4.0", "Unlicense", "WTFPL"}
OWN_RIGHTS = re.compile(
    rb"creativecommons\.org/licenses|creative commons|licen[sc]ed (by|under)|<!--[^>]*licen[sc]e|-License\b"
    rb"|commercial license|copyright|\(c\) ?\d{4}|\xc2\xa9|<dc:rights>|for distribution", re.I)
MAX_BYTES = 100_000
MAX_PER_REPOSITORY = 2
PAGES = 2
QUERIES = [
    "path", "rect", "circle", "ellipse", "line", "polyline", "polygon", "text tspan", "textPath", "image", "use symbol",
    "linearGradient", "radialGradient gradientTransform", "clipPath", "mask", "pattern patternUnits",
    "marker orient", "filter feGaussianBlur", "feColorMatrix", "feDropShadow", "feTurbulence",
    "animate", "animateTransform", "animateMotion", "style class", "opacity", "stroke-dasharray", "transform matrix",
    "foreignObject", "switch", "inkscape", "sketch", "illustrator", "figma", "mermaid", "graphviz", "badge shields",
    "icon currentColor", "logo", "diagram", "chart", "map", "flag", "illustration",
]


def api(path):
    """The JSON of a GitHub API call, or None if there is nothing. Waits when the rate limit is hit."""
    for attempt in range(6):
        done = subprocess.run(["gh", "api", path], capture_output=True, text=True)
        if done.returncode == 0:
            return json.loads(done.stdout)
        if "rate limit" not in done.stderr.lower():
            print("  no answer:", path[:90], done.stderr.strip()[:90], file=sys.stderr)
            return None
        time.sleep(20 * (attempt + 1))
    return None


def candidates():
    """Search hits, taking one of each query in turn so that the features stay mixed."""
    for page in range(1, PAGES + 1):
        results = []
        for query in QUERIES:
            q = urllib.parse.quote(f"{query} extension:svg size:<{MAX_BYTES}")
            found = api(f"search/code?per_page=100&page={page}&q={q}") or {"items": []}
            print(f"{query}, page {page}: {len(found['items'])} hits", file=sys.stderr)
            results.append([(query, item) for item in found["items"]])
            time.sleep(6.5)
        while any(results):
            for hits in results:
                if hits:
                    yield hits.pop(0)


def license_of(repository, cache={}):
    """SPDX id, URL of the license file and its copyright line, or None."""
    if repository not in cache:
        answer = api(f"repos/{repository}/license")
        spdx = ((answer or {}).get("license") or {}).get("spdx_id")
        if spdx in LICENSES:
            text = base64.b64decode(answer.get("content") or "").decode("utf-8", "replace")
            line = next((l.strip() for l in text.splitlines()
                         if re.match(r"\s*copyright\s.*\d{4}", l, re.I) and "[" not in l), None)
            cache[repository] = (spdx, answer["html_url"], line)
        else:
            cache[repository] = None
    return cache[repository]


def add_license_texts(svg, repository, commit, spdx):
    """Writes the license text, and the notice if there is one, next to the file. Returns whether there is a text."""
    at_commit = api(f"repos/{repository}/license?ref={commit}")
    answer = at_commit or api(f"repos/{repository}/license")
    if not (answer or {}).get("content"):
        print("  no license text:", svg.name, file=sys.stderr)
        return False
    found = (answer.get("license") or {}).get("spdx_id")
    if not at_commit or found != spdx:
        print(f"  check license: {svg.name} {spdx}, now {found}, at commit: {bool(at_commit)}", file=sys.stderr)
    if spdx == "Apache-2.0":
        for entry in api(f"repos/{repository}/contents?ref={commit}") or ():
            if entry["type"] == "file" and re.fullmatch(r"NOTICE(\.\w+)?", entry["name"], re.I):
                svg.with_suffix(".notice.txt").write_bytes(download(entry["download_url"]))
    svg.with_suffix(".license.txt").write_bytes(base64.b64decode(answer["content"]))
    return True


def commit_of(url):
    return re.search(r"/blob/([0-9a-f]{40})/", url)[1]


def download(url):
    request = urllib.request.Request(url, headers={"User-Agent": "svg-corpus-fetcher"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read(MAX_BYTES + 1)


def refusal(data, hashes):
    """Why not to take this file, or None."""
    if len(data) > MAX_BYTES:
        return "too big"
    if hashlib.sha256(data).hexdigest() in hashes:
        return "duplicate"
    if OWN_RIGHTS.search(data):
        return "names a license or rights of its own"
    try:
        root = ElementTree.fromstring(data)
    except (ElementTree.ParseError, ValueError, LookupError) as e:
        return f"not well-formed: {e}"
    return None if root.tag.split("}")[-1] == "svg" else "root is no svg"


def is_plain(value):
    """Whether ddot reads the value as it is."""
    return not re.search(r"\.\.|,,|;;|!!|\s{2}|\n", value)


def main():
    corpus = pathlib.Path(sys.argv[1])
    count = int(sys.argv[2]) if len(sys.argv) > 2 else 500
    corpus.mkdir(parents=True, exist_ok=True)
    sources, hashes, per_repository = set(), set(), {}
    for meta in corpus.glob("*.meta.ddot"):
        text = meta.read_text("utf-8")
        sources.add(re.search(r"\.\. source \.\. (\S+)", text)[1])
        hashes.add(re.search(r"\.\.sha256\.\. (\S+)", text)[1])
        repository = re.search(r"\.\.repository\.\. https://github.com/(\S+)", text)[1]
        svg = meta.with_name(meta.name.replace(".meta.ddot", ".svg"))
        if not svg.with_suffix(".license.txt").exists():
            add_license_texts(svg, repository, commit_of(text), re.search(r"\.\.license\.\. (\S+)", text)[1])
        per_repository[repository] = per_repository.get(repository, 0) + 1
    number = len(sources)
    last = max((int(meta.name[:4]) for meta in corpus.glob("*.meta.ddot")), default=0)
    for query, item in candidates() if number < count else ():
        repository, url = item["repository"]["full_name"], item["html_url"]
        if url in sources or per_repository.get(repository, 0) >= MAX_PER_REPOSITORY or not is_plain(url):
            continue
        license = license_of(repository)
        if license is None:
            continue
        sources.add(url)
        try:
            data = download(url.replace("https://github.com/", "https://raw.githubusercontent.com/", 1)
                            .replace("/blob/", "/", 1))
        except OSError as e:
            print("  no download:", url, e, file=sys.stderr)
            continue
        reason = refusal(data, hashes)
        if reason:
            print("  refused:", url, reason, file=sys.stderr)
            continue
        spdx, license_url, copyright = license
        sha = hashlib.sha256(data).hexdigest()
        slug = re.sub(r"[^a-z0-9]+", "-", pathlib.PurePosixPath(item["path"]).stem.lower()).strip("-")[:40].strip("-")
        name = f"{last + 1:04d}-{slug}" if slug else f"{last + 1:04d}"
        now = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
        lines = [f"ddot.it/this .. source .. {url}", f"..repository.. https://github.com/{repository}",
                 f"..retrieved.. {now}", f"..license.. {spdx}", f"..license file.. {license_url}"]
        if copyright:
            copyright = re.sub(r"\s*<?\S+@\S+>?", "", re.sub(r"\s+", " ", copyright))
        if copyright and is_plain(copyright):
            lines.append(f"..copyright.. {copyright}")
        lines += [f"..found by.. {query}", f"..sha256.. {sha}"]
        if not add_license_texts(corpus / f"{name}.svg", repository, commit_of(url), spdx):
            continue
        (corpus / f"{name}.svg").write_bytes(data)
        (corpus / f"{name}.meta.ddot").write_text("\n".join(lines) + "\n", "utf-8")
        hashes.add(sha)
        per_repository[repository] = per_repository.get(repository, 0) + 1
        number += 1
        last += 1
        if number >= count:
            break
    print(f"{number} files", file=sys.stderr)


main()
