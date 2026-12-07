#!/usr/bin/env python3
"""Assemble learn/parts/*.html into ../learn.html and check the fragments.

Usage: python3 learn/build.py            (build + check)
       python3 learn/build.py --check F  (check one fragment only)
"""
import sys, re, pathlib
from html.parser import HTMLParser

HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "learn.html"
ALLOWED = set("""a abbr article h1 b br button code details div em figure figcaption h2 h3 h4 header hr i input
kbd label li ol p pre s section small span strong sub summary sup table tbody td th thead tr u ul mark""".split())
VOID = {"br", "hr", "input"}


class Checker(HTMLParser):
    def __init__(self, name):
        super().__init__(convert_charrefs=True)
        self.name, self.stack, self.errs, self.ids = name, [], [], []
        self.modules, self.in_quiz, self.quiz_ok, self.quiz_opts = [], None, 0, 0

    def err(self, msg):
        self.errs.append(f"{self.name}:{self.getpos()[0]}: {msg}")

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag not in ALLOWED:
            self.err(f"tag <{tag}> not allowed (unescaped < in code? write &lt;)")
        if "id" in a:
            self.ids.append((a["id"], self.getpos()[0]))
        cls = (a.get("class") or "").split()
        if tag == "section" and "module" in cls:
            if not a.get("id") or not a.get("data-nav"):
                self.err("section.module needs id and data-nav")
            self.modules.append({"id": a.get("id"), "nav": a.get("data-nav"), "subs": []})
        if tag == "h3" and a.get("id") and a.get("data-nav") and self.modules:
            self.modules[-1]["subs"].append((a["id"], a["data-nav"]))
        if "quiz" in cls and tag == "div":
            if not a.get("id"):
                self.err("div.quiz needs a unique id")
            self.in_quiz, self.quiz_ok, self.quiz_opts = len(self.stack), 0, 0
        if "opt" in cls:
            self.quiz_opts += 1
            if "data-ok" in a:
                self.quiz_ok += 1
        if tag not in VOID:
            self.stack.append(tag)

    def handle_endtag(self, tag):
        if tag in VOID:
            return
        if not self.stack or self.stack[-1] != tag:
            self.err(f"mismatched </{tag}>, open: {self.stack[-3:]}")
            if tag in self.stack:
                while self.stack and self.stack.pop() != tag:
                    pass
            return
        self.stack.pop()
        if self.in_quiz is not None and len(self.stack) == self.in_quiz:
            if self.quiz_ok != 1 or self.quiz_opts < 2:
                self.err(f"quiz needs >=2 options and exactly one data-ok (has {self.quiz_opts} opts, {self.quiz_ok} ok)")
            self.in_quiz = None


def check(path):
    c = Checker(path.name)
    c.feed(path.read_text())
    c.close()
    if c.stack:
        c.errs.append(f"{path.name}: unclosed tags at end: {c.stack}")
    return c


def main():
    if len(sys.argv) > 2 and sys.argv[1] == "--check":
        c = check(pathlib.Path(sys.argv[2]))
        print("\n".join(c.errs) or f"OK {sys.argv[2]}: {len(c.modules)} module(s), {len(c.ids)} ids")
        sys.exit(1 if c.errs else 0)
    parts = sorted((HERE / "parts").glob("*.html"))
    errs, nav, seen, body = [], [], {}, []
    for p in parts:
        c = check(p)
        errs += c.errs
        for i, line in c.ids:
            if i in seen:
                errs.append(f"{p.name}:{line}: duplicate id '{i}' (also in {seen[i]})")
            seen[i] = p.name
        for m in c.modules:
            group = m["nav"].split("|")[0] if "|" in m["nav"] else None
            label = m["nav"].split("|")[-1]
            if group:
                nav.append(f'<div class="navhead">{group}</div>')
            nav.append(f'<a class="navm" data-m="{m["id"]}" href="#{m["id"]}"><span>{label}</span><i></i></a>')
            nav += [f'<a class="lvl2" href="#{i}">{t}</a>' for i, t in m["subs"]]
        body.append(f"<!-- ===== {p.name} ===== -->\n" + p.read_text())
    if errs:
        print("\n".join(errs))
        sys.exit(1)
    shell = (HERE / "shell.html").read_text()
    OUT.write_text(shell.replace("<!--NAV-->", "\n  ".join(nav)).replace("<!--PARTS-->", "\n".join(body)))
    print(f"built {OUT} from {len(parts)} parts, {OUT.stat().st_size // 1024} KB")


main()
