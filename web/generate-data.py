#!/usr/bin/env python3
"""Generate web/data.js from the Android Java catalogue sources.

Parses (stdlib only, no regex scraping of string contents):
  app/src/main/java/com/example/studysprint/data/CurriculumCatalogue.java
      add(list, cs|bba, semester, name...)  + UNIVERSITY_SUGGESTIONS
  app/src/main/java/com/example/studysprint/data/ResourceCatalogue.java
      teacher(list, key, name, provider, degree, subjects, topics,
              language, level, style, url)
      resource(list, key, title, provider, teacher, type, description,
               degree, subject, topic, difficulty, language, url, costStatus)
      VERIFIED_AT constant
  app/src/main/java/com/example/studysprint/data/QuestionBank.java
      add(l, degree, subject, topic, question, optA, optB, optC, optD,
          correctIndex, explanation)
  app/src/main/java/com/example/studysprint/data/CareerRoadmaps.java
      new Roadmap(degree, title, skills, courses, projects, portfolio,
                  interview, tools, milestones)

The Java sources are tokenised properly, so escaped quotes/backslashes,
unicode escapes, string concatenation with '+' (including across lines),
comments, and local String variables (CS/BBA/cs/bba, AcademicProfile.DEGREE_*,
and locals such as `gate`/`hindi` in ResourceCatalogue) are all handled.
Nothing is invented: every value in data.js comes from those sources.

Usage:  python3 web/generate-data.py
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA_DIR = ROOT / "app/src/main/java/com/example/studysprint/data"
OUT = Path(__file__).resolve().parent / "data.js"

# --------------------------------------------------------------------------
# Java tokeniser
# --------------------------------------------------------------------------

ESCAPES = {
    "n": "\n", "t": "\t", "r": "\r", "b": "\b", "f": "\f",
    '"': '"', "'": "'", "\\": "\\",
}


def decode_java_string(raw, where):
    """Decode the inside of a Java string/char literal (escapes included)."""
    out = []
    i = 0
    while i < len(raw):
        ch = raw[i]
        if ch != "\\":
            out.append(ch)
            i += 1
            continue
        i += 1
        if i >= len(raw):
            raise ValueError(f"{where}: dangling backslash in string literal")
        esc = raw[i]
        if esc in ESCAPES:
            out.append(ESCAPES[esc])
            i += 1
        elif esc == "u":
            # Java allows repeated u, e.g. \\uu0041
            while i < len(raw) and raw[i] == "u":
                i += 1
            digits = raw[i:i + 4]
            if len(digits) != 4 or any(c not in "0123456789abcdefABCDEF" for c in digits):
                raise ValueError(f"{where}: bad unicode escape \\u{digits}")
            out.append(chr(int(digits, 16)))
            i += 4
        elif esc in "01234567":
            j = i
            while j < len(raw) and j < i + 3 and raw[j] in "01234567":
                j += 1
            out.append(chr(int(raw[i:j], 8)))
            i = j
        else:
            raise ValueError(f"{where}: unknown escape \\{esc}")
    return "".join(out)


class Token:
    __slots__ = ("kind", "value", "line")

    def __init__(self, kind, value, line):
        self.kind = kind      # STRING | IDENT | NUMBER | SYMBOL
        self.value = value
        self.line = line

    def __repr__(self):
        return f"<{self.kind} {self.value!r} @{self.line}>"


def tokenise(source, where):
    tokens = []
    i, line, n = 0, 1, len(source)
    while i < n:
        ch = source[i]
        if ch == "\n":
            line += 1
            i += 1
        elif ch.isspace():
            i += 1
        elif source.startswith("//", i):
            while i < n and source[i] != "\n":
                i += 1
        elif source.startswith("/*", i):
            end = source.find("*/", i + 2)
            if end == -1:
                raise ValueError(f"{where}:{line}: unterminated block comment")
            line += source[i:end].count("\n")
            i = end + 2
        elif ch in "\"'":
            quote, start_line = ch, line
            i += 1
            raw = []
            while i < n and source[i] != quote:
                if source[i] == "\n":
                    raise ValueError(f"{where}:{start_line}: newline in string literal")
                if source[i] == "\\" and i + 1 < n:
                    raw.append(source[i:i + 2])
                    i += 2
                else:
                    raw.append(source[i])
                    i += 1
            if i >= n:
                raise ValueError(f"{where}:{start_line}: unterminated string literal")
            i += 1  # closing quote
            tokens.append(Token("STRING", decode_java_string("".join(raw), f"{where}:{start_line}"), start_line))
        elif ch.isalpha() or ch in "_$":
            j = i
            while j < n and (source[j].isalnum() or source[j] in "_$"):
                j += 1
            tokens.append(Token("IDENT", source[i:j], line))
            i = j
        elif ch.isdigit():
            j = i
            while j < n and (source[j].isalnum() or source[j] in "._"):
                j += 1
            tokens.append(Token("NUMBER", source[i:j], line))
            i = j
        else:
            tokens.append(Token("SYMBOL", ch, line))
            i += 1
    return tokens


# --------------------------------------------------------------------------
# Expression evaluation over token slices
# --------------------------------------------------------------------------

def split_top_level(tokens, separator=","):
    """Split a token slice on separator symbols at nesting depth 0."""
    parts, current, depth = [], [], 0
    for tok in tokens:
        if tok.kind == "SYMBOL" and tok.value in "([{":
            depth += 1
        elif tok.kind == "SYMBOL" and tok.value in ")]}":
            depth -= 1
        if depth == 0 and tok.kind == "SYMBOL" and tok.value == separator:
            parts.append(current)
            current = []
        else:
            current.append(tok)
    if current or parts:
        parts.append(current)
    return parts


def find_matching(tokens, open_idx, where):
    pairs = {"(": ")", "[": "]", "{": "}"}
    opening = tokens[open_idx].value
    closing = pairs[opening]
    depth = 0
    for idx in range(open_idx, len(tokens)):
        tok = tokens[idx]
        if tok.kind != "SYMBOL":
            continue
        if tok.value == opening:
            depth += 1
        elif tok.value == closing:
            depth -= 1
            if depth == 0:
                return idx
    raise ValueError(f"{where}:{tokens[open_idx].line}: unbalanced {opening!r}")


def eval_expr(tokens, env, where):
    """Evaluate a Java constant expression: string/number literal, known
    variable, qualified DEGREE_* constant, parenthesised expr, or a
    '+'-concatenation of those. Anything else is a hard error so a parser
    gap can never silently drop or invent data."""
    if not tokens:
        raise ValueError(f"{where}: empty expression")
    parts = split_top_level(tokens, "+")
    if len(parts) > 1:
        values = [eval_expr(part, env, where) for part in parts]
        if all(isinstance(v, str) for v in values):
            return "".join(values)
        raise ValueError(f"{where}: '+' concatenation of non-strings: {values!r}")

    tok = tokens[0]
    if len(tokens) == 1 and tok.kind == "STRING":
        return tok.value
    if len(tokens) == 1 and tok.kind == "NUMBER":
        text = tok.value.rstrip("lLfFdD").replace("_", "")
        try:
            return int(text, 0)
        except ValueError:
            return float(text)
    if (len(tokens) == 2 and tokens[0].kind == "SYMBOL" and tokens[0].value == "-"
            and tokens[1].kind == "NUMBER"):
        return -eval_expr(tokens[1:], env, where)
    if (len(tokens) >= 2 and tokens[0].kind == "SYMBOL" and tokens[0].value == "("
            and tokens[-1].kind == "SYMBOL" and tokens[-1].value == ")"):
        return eval_expr(tokens[1:-1], env, where)
    if all(t.kind == "IDENT" or (t.kind == "SYMBOL" and t.value == ".") for t in tokens):
        names = [t.value for t in tokens if t.kind == "IDENT"]
        last = names[-1]
        if last == "DEGREE_CS":
            return "CS"
        if last == "DEGREE_BBA":
            return "BBA"
        if len(names) == 1 and last in env:
            return env[last]
        raise ValueError(f"{where}: unknown identifier {'.'.join(names)!r} "
                         f"(known: {sorted(env)})")
    raise ValueError(f"{where}: unsupported expression {tokens!r}")


def eval_args(arg_slices, env, where):
    """Evaluate already-split argument token slices."""
    return [eval_expr(arg, env, where) for arg in arg_slices]


# --------------------------------------------------------------------------
# Per-file scan: track String variable declarations, collect catalogue calls
# --------------------------------------------------------------------------

def scan(filename):
    """Yield (call_name, arg_token_slices, env_snapshot, line) for each
    bare add()/teacher()/resource() call and each `new Roadmap(...)`,
    plus ('__array__', name, [values], line) for String[] constants and
    ('__constant__', name, value, line) for String constants."""
    path = DATA_DIR / filename
    tokens = tokenise(path.read_text(encoding="utf-8"), filename)
    env = {"CS": "CS", "BBA": "BBA", "cs": "CS", "bba": "BBA"}
    results = []
    i, paren_depth = 0, 0
    while i < len(tokens):
        tok = tokens[i]
        prev = tokens[i - 1] if i > 0 else None

        if tok.kind == "SYMBOL" and tok.value == "(":
            paren_depth += 1
            i += 1
            continue
        if tok.kind == "SYMBOL" and tok.value == ")":
            paren_depth -= 1
            i += 1
            continue

        # String[] NAME = { "a", "b", ... };
        if (paren_depth == 0 and tok.kind == "IDENT" and tok.value == "String"
                and i + 5 < len(tokens)
                and tokens[i + 1].value == "[" and tokens[i + 2].value == "]"
                and tokens[i + 3].kind == "IDENT"
                and tokens[i + 4].value == "=" and tokens[i + 5].value == "{"):
            close = find_matching(tokens, i + 5, filename)
            inner = tokens[i + 6:close]
            values = [eval_expr(part, env, f"{filename}:{tok.line}")
                      for part in split_top_level(inner) if part]
            results.append(("__array__", tokens[i + 3].value, values, tok.line))
            i = close + 1
            continue

        # String name = expr [, name2 = expr ...] ;   (locals & constants,
        # but not method parameters, which sit inside parentheses)
        if (paren_depth == 0 and tok.kind == "IDENT" and tok.value == "String"
                and i + 2 < len(tokens) and tokens[i + 1].kind == "IDENT"
                and tokens[i + 2].value in ("=", ",", ";")):
            semi = i
            depth = 0
            while semi < len(tokens):
                t = tokens[semi]
                if t.kind == "SYMBOL" and t.value in "([{":
                    depth += 1
                elif t.kind == "SYMBOL" and t.value in ")]}":
                    depth -= 1
                elif depth == 0 and t.kind == "SYMBOL" and t.value == ";":
                    break
                semi += 1
            for declarator in split_top_level(tokens[i + 1:semi]):
                if not declarator or declarator[0].kind != "IDENT":
                    continue
                name = declarator[0].value
                if len(declarator) >= 3 and declarator[1].value == "=":
                    value = eval_expr(declarator[2:], env, f"{filename}:{tok.line}")
                    env[name] = value
                    results.append(("__constant__", name, value, tok.line))
            i = semi + 1
            continue

        # new Roadmap(...)
        if (tok.kind == "IDENT" and tok.value == "new" and i + 2 < len(tokens)
                and tokens[i + 1].kind == "IDENT" and tokens[i + 1].value == "Roadmap"
                and tokens[i + 2].value == "("):
            close = find_matching(tokens, i + 2, filename)
            results.append(("Roadmap", split_top_level(tokens[i + 3:close]),
                            dict(env), tok.line))
            i = close + 1
            continue

        # Bare add(...) / teacher(...) / resource(...) calls. Excludes method
        # definitions (preceded by `void`) and member calls such as
        # list.add(...) inside the helper methods themselves.
        if (tok.kind == "IDENT" and tok.value in ("add", "teacher", "resource")
                and i + 1 < len(tokens) and tokens[i + 1].value == "("
                and not (prev and prev.kind == "SYMBOL" and prev.value == ".")
                and not (prev and prev.kind == "IDENT" and prev.value == "void")):
            close = find_matching(tokens, i + 1, filename)
            results.append((tok.value, split_top_level(tokens[i + 2:close]),
                            dict(env), tok.line))
            i = close + 1
            continue

        i += 1
    return results


def expect_arity(name, args, expected, filename, line):
    if len(args) != expected:
        raise ValueError(f"{filename}:{line}: {name}() has {len(args)} args, "
                         f"expected {expected}")


def first_arg_is_list(args):
    return (len(args) >= 1 and len(args[0]) == 1
            and args[0][0].kind == "IDENT" and args[0][0].value in ("list", "l"))


# --------------------------------------------------------------------------
# Build each collection
# --------------------------------------------------------------------------

def build_subjects_and_universities():
    filename = "CurriculumCatalogue.java"
    subjects, universities = [], []
    for item in scan(filename):
        if item[0] == "__array__" and item[1] == "UNIVERSITY_SUGGESTIONS":
            universities = item[2]
        elif item[0] == "add":
            _, args, env, line = item
            if not first_arg_is_list(args) or len(args) < 4:
                raise ValueError(f"{filename}:{line}: unexpected add() shape")
            values = eval_args(args[1:], env, f"{filename}:{line}")
            degree, semester, names = values[0], values[1], values[2:]
            if degree not in ("CS", "BBA") or not isinstance(semester, int):
                raise ValueError(f"{filename}:{line}: bad degree/semester {degree!r}/{semester!r}")
            for name in names:
                if not isinstance(name, str) or not name:
                    raise ValueError(f"{filename}:{line}: bad subject name {name!r}")
                subjects.append({"degree": degree, "semester": semester, "name": name})
    return subjects, universities


TEACHER_FIELDS = ["key", "name", "provider", "degree", "subjects", "topics",
                  "language", "level", "style", "url"]
RESOURCE_FIELDS = ["key", "title", "provider", "teacher", "type", "description",
                   "degree", "subject", "topic", "difficulty", "language",
                   "url", "costStatus"]


def build_teachers_and_resources():
    filename = "ResourceCatalogue.java"
    teachers, resources, verified_at = [], [], None
    for item in scan(filename):
        if item[0] == "__constant__" and item[1] == "VERIFIED_AT":
            verified_at = item[2]
        elif item[0] in ("teacher", "resource"):
            name, args, env, line = item
            fields = TEACHER_FIELDS if name == "teacher" else RESOURCE_FIELDS
            if not first_arg_is_list(args):
                raise ValueError(f"{filename}:{line}: {name}() first arg is not the list")
            expect_arity(name, args, len(fields) + 1, filename, line)
            values = eval_args(args[1:], env, f"{filename}:{line}")
            if not all(isinstance(v, str) for v in values):
                raise ValueError(f"{filename}:{line}: {name}() has a non-string field: {values!r}")
            entry = dict(zip(fields, values))
            (teachers if name == "teacher" else resources).append(entry)
    if not verified_at:
        raise ValueError(f"{filename}: VERIFIED_AT constant not found")
    for resource in resources:
        resource["verifiedAt"] = verified_at
    return teachers, resources, verified_at


def build_questions():
    filename = "QuestionBank.java"
    questions = []
    for item in scan(filename):
        if item[0] != "add":
            continue
        _, args, env, line = item
        if not first_arg_is_list(args):
            raise ValueError(f"{filename}:{line}: add() first arg is not the list")
        expect_arity("add", args, 11, filename, line)
        v = eval_args(args[1:], env, f"{filename}:{line}")
        degree, subject, topic, question = v[0], v[1], v[2], v[3]
        options, correct, explanation = v[4:8], v[8], v[9]
        questions.append({
            "degree": degree, "subject": subject, "topic": topic,
            "question": question, "options": options,
            "correctIndex": correct, "explanation": explanation,
        })
    return questions


ROADMAP_FIELDS = ["degree", "title", "skills", "courses", "projects",
                  "portfolio", "interview", "tools", "milestones"]


def build_roadmaps():
    filename = "CareerRoadmaps.java"
    roadmaps = []
    for item in scan(filename):
        if item[0] != "Roadmap":
            continue
        _, args, env, line = item
        expect_arity("Roadmap", args, len(ROADMAP_FIELDS), filename, line)
        values = eval_args(args, env, f"{filename}:{line}")
        if not all(isinstance(v, str) for v in values):
            raise ValueError(f"{filename}:{line}: Roadmap has a non-string field: {values!r}")
        roadmaps.append(dict(zip(ROADMAP_FIELDS, values)))
    return roadmaps


# --------------------------------------------------------------------------
# Validation + output
# --------------------------------------------------------------------------

def validate(data):
    problems = []
    for coll in ("subjects", "universities", "teachers", "resources",
                 "questions", "roadmaps"):
        if not data[coll]:
            problems.append(f"{coll} is empty")
    for label, entries in (("teacher", data["teachers"]), ("resource", data["resources"])):
        keys = [e["key"] for e in entries]
        dupes = sorted({k for k in keys if keys.count(k) > 1})
        if dupes:
            problems.append(f"duplicate {label} keys: {dupes}")
        for e in entries:
            if not e["url"].startswith(("http://", "https://")):
                problems.append(f"{label} {e['key']!r} url does not start with http: {e['url']!r}")
    for idx, q in enumerate(data["questions"]):
        if len(q["options"]) != 4 or not all(isinstance(o, str) and o for o in q["options"]):
            problems.append(f"question {idx} ({q['subject']}) does not have 4 options")
        if not isinstance(q["correctIndex"], int) or not 0 <= q["correctIndex"] < 4:
            problems.append(f"question {idx} ({q['subject']}) bad correctIndex {q['correctIndex']!r}")
    return problems


def main():
    subjects, universities = build_subjects_and_universities()
    teachers, resources, verified_at = build_teachers_and_resources()
    data = {
        "verifiedAt": verified_at,
        "universities": universities,
        "subjects": subjects,
        "teachers": teachers,
        "resources": resources,
        "questions": build_questions(),
        "roadmaps": build_roadmaps(),
    }
    problems = validate(data)
    if problems:
        for problem in problems:
            print(f"ERROR: {problem}", file=sys.stderr)
        return 1

    header = (
        "// GENERATED from the Android Java catalogue sources in\n"
        "// app/src/main/java/com/example/studysprint/data/ "
        "(CurriculumCatalogue.java,\n"
        "// ResourceCatalogue.java, QuestionBank.java, CareerRoadmaps.java).\n"
        "// Do not hand-edit. Regenerate with: python3 web/generate-data.py\n"
    )
    body = json.dumps(data, indent=2, ensure_ascii=False)
    OUT.write_text(
        header
        + f"const SS_DATA = {body};\n"
        + 'if (typeof window !== "undefined") { window.SS_DATA = SS_DATA; }\n',
        encoding="utf-8",
    )
    counts = {k: len(v) for k, v in data.items() if isinstance(v, list)}
    print(f"wrote {OUT.relative_to(ROOT)} "
          f"({OUT.stat().st_size} bytes), verifiedAt={verified_at}")
    for name, count in counts.items():
        print(f"  {name}: {count}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
