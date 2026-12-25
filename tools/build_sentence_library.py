# -*- coding: utf-8 -*-
"""
Combines batch_01..batch_07 (61 curated sentences) and batch_08..batch_11 (159 audited
& rewritten/polished sentences) into one unified offline file:
  app/src/main/assets/sentence_library.json
with strict 6-key schema:
  id, level, korean, english, nepali, markdown

Also validates every single entry, token, particle, predicate, grammar rule,
table formatting, and required section ### A. .. ### I.
"""

import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))

from sentence_grammar_db import GRAMMARS, PARTICLES, PREDICATES
from sentence_rewrites import REWRITES
from sentence_token_lexicon_a import TOKENS_A
from sentence_token_lexicon_b import TOKENS_B

TOKENS = {**TOKENS_A, **TOKENS_B}

BATCH_DIR = os.path.join(ROOT, "app", "src", "main", "assets", "sentence_library")
OUT_FILE = os.path.join(ROOT, "app", "src", "main", "assets", "sentence_library.json")


def cell(text: str) -> str:
    return text.replace("|", "·").replace("\n", " ").strip()


def context_note(ko: str, gram_ids: list[str], level: str) -> str:
    if ko.endswith("?") or "까?" in ko or "요?" in ko:
        return (
            "दैनिक जीवन वा कार्यस्थलमा अरूलाई विनम्र रूपमा सोधपुछ गर्दा (`해요체` प्रश्न) "
            "यो वाक्य प्रयोग गरिन्छ। वाक्यको अन्त्यमा स्वर अलि माथि उठाएर सोध्नुहोस्।"
        )
    if "hamnida" in gram_ids:
        return (
            "ग्राहक सेवा, कार्यालय वा आदरणीय व्यक्तिसँग औपचारिक विनम्र शैली (`합니다체`) मा "
            "बोल्दा यो वाक्य अत्यन्त उपयुक्त र शिष्ट सुनिन्छ।"
        )
    if "ji_maseyo" in gram_ids:
        return (
            "सुरक्षा वा नियमको पालना गर्न कसैलाई विनम्रतापूर्वक सचेत गराउँदा (`-지 마세요`) "
            "र कारण सम्झाउँदा यो वाक्य प्रयोग गरिन्छ।"
        )
    if "euseyo" in gram_ids or "eo_juseyo" in gram_ids:
        return (
            "दैनिक व्यवहार वा कामको ठाउँमा अरूलाई विनम्र अनुरोध वा स्पष्ट निर्देशन दिँदा "
            "यो वाक्य प्रयोग गर्न सकिन्छ।"
        )
    if "eul_geyo" in gram_ids:
        return (
            "श्रोतासँग आफ्नो तुरुन्तको योजना वा वाचा (`-(으)ㄹ게요`) विनम्र रूपमा बताउँदा "
            "यो स्वाभाविक कोरियन अभिव्यक्ति प्रयोग गरिन्छ।"
        )
    if level == "Intermediate":
        return (
            "परिस्थिति, कारण वा अवस्था जोडेर प्रस्ट र स्वाभाविक विनम्र कोरियन (`해요체`) मा "
            "आफ्नो कुरा राख्दा यो वाक्य उपयोगी हुन्छ।"
        )
    return (
        "दैनिक कुराकानी, बजार, यातायात वा कार्यस्थलमा विनम्र शैली (`해요체`) मा "
        "स्पष्ट कुरा गर्दा यो वाक्य सहजै प्रयोग गर्न सकिन्छ।"
    )


def build_rich_markdown(item: dict) -> str:
    ko = item["korean"].strip()
    en = item["english"].strip()
    ne = item["nepali"].strip()
    level = item.get("level", "Beginner").strip() or "Beginner"

    raw_tokens = ko.split()
    parsed = []
    for raw in raw_tokens:
        clean = raw.rstrip(".?!,")
        if clean not in TOKENS:
            raise KeyError(f"Unmapped token '{clean}' in sentence {item['id']}: {ko}")
        base, tok_ne, tok_en, role, kind, p_ids, pred_ids, g_ids = TOKENS[clean]
        parsed.append({
            "raw": raw,
            "clean": clean,
            "base": base,
            "ne": tok_ne,
            "en": tok_en,
            "role": role,
            "kind": kind,
            "p_ids": list(p_ids),
            "pred_ids": list(pred_ids),
            "g_ids": list(g_ids),
        })

    # Collect unique particles, predicates, and grammars in sentence order
    seen_p = {}
    seen_pred = {}
    seen_g = []
    for tok in parsed:
        for pid in tok["p_ids"]:
            seen_p.setdefault(pid, []).append(tok["clean"])
        for prid in tok["pred_ids"]:
            seen_pred.setdefault(prid, []).append(tok["clean"])
        for gid in tok["g_ids"]:
            if gid not in seen_g:
                seen_g.append(gid)

    # Prefer specific case particles over omission-note when real particles also appear
    real_particles = [pid for pid in seen_p if pid != "man_eun_none"]
    particle_order = real_particles if real_particles else list(seen_p.keys())

    if not seen_g:
        if any("니다" in t["clean"] or "습니다" in t["clean"] or "ㅂ니다" in t["clean"] for t in parsed):
            seen_g.append("hamnida")
        else:
            seen_g.append("ayo_eoyo")

    # Section A
    lines_a = [
        "### A. पूरा वाक्य र अर्थ",
        "",
        f"- **Korean:** {ko}",
        f"- **English:** {en}",
        f"- **नेपाली:** {ne}",
        "",
        f"**कहिले र कसरी प्रयोग गर्ने:** {context_note(ko, seen_g, level)}",
    ]

    # Section B
    lines_b = [
        "### B. शब्द-शब्दको व्याख्या",
        "",
        "| शब्द | मूल रूप | अहिलेको रूप | अर्थ (NE / EN) | परिवर्तन र भूमिका |",
        "|---|---|---|---|---|",
    ]
    for tok in parsed:
        lines_b.append(
            f"| **{cell(tok['clean'])}** | {cell(tok['base'])} | {cell(tok['clean'])} | "
            f"{cell(tok['ne'])} / {cell(tok['en'])} | {cell(tok['role'])} |"
        )

    # Section C
    lines_c = ["### C. Particles (विभक्ति / 조사) को व्याख्या", ""]
    if particle_order:
        for idx, pid in enumerate(particle_order, start=1):
            pinfo = PARTICLES[pid]
            toks_str = ", ".join(f"`{t}`" for t in dict.fromkeys(seen_p[pid]))
            lines_c.extend([
                f"{idx}. {pinfo['title']}",
                f"   - **वाक्यमा प्रयोग:** {toks_str}",
                f"   - **आधारभूत नियम:** {pinfo['base']}",
                f"   - **अर्थ र काम:** {pinfo['ne']}",
                f"   - **सावधानी / तुलना:** {pinfo['compare']}",
                "",
            ])
        if lines_c[-1] == "":
            lines_c.pop()
    else:
        pinfo = PARTICLES["man_eun_none"]
        lines_c.extend([
            f"1. {pinfo['title']}",
            f"   - **नियम:** {pinfo['base']}",
            f"   - **व्याख्या:** {pinfo['ne']}",
            f"   - **सावधानी / तुलना:** {pinfo['compare']}",
        ])

    # Section D
    lines_d = ["### D. Verb र Adjective (क्रिया / विशेषण) को व्याख्या", ""]
    if seen_pred:
        for idx, (prid, used_toks) in enumerate(seen_pred.items(), start=1):
            ne_m, en_m, stem, rule_note, tenses = PREDICATES[prid]
            dict_form = prid.split("_")[0]
            used_str = ", ".join(f"`{t}`" for t in dict.fromkeys(used_toks))
            lines_d.extend([
                f"{idx}. **{used_str}** ← मूल रूप (사전형): **`{dict_form}`**",
                f"   - **नेपाली / English अर्थ:** {ne_m} / {en_m}",
                f"   - **मूल भाग (Stem):** `{stem}`",
                f"   - **परिवर्तन नियम:** {rule_note}",
                f"   - **अन्य कालहरू (वर्तमान / भूत / भविष्य):** `{tenses}`",
                "",
            ])
        if lines_d[-1] == "":
            lines_d.pop()
    else:
        ne_m, en_m, stem, rule_note, tenses = PREDICATES["이다"]
        lines_d.extend([
            f"1. मुख्य वाक्य नाम-समूह वा विनम्र अन्त्य **`{parsed[-1]['clean']}`** मा टुङ्गिएको छ।",
            f"   - **आधारभूत क्रिया/सहायक (`이다`):** {ne_m} / {en_m}",
            f"   - **परिवर्तन नियम:** {rule_note}",
            f"   - **अन्य कालहरू:** `{tenses}`",
        ])

    # Section E
    lines_e = ["### E. Adverb र अन्य शब्दहरू", ""]
    non_pred_support = [t for t in parsed if t["kind"] in ("adv", "num", "pron")]
    if non_pred_support:
        seen_support = set()
        for tok in non_pred_support:
            if tok["clean"] in seen_support:
                continue
            seen_support.add(tok["clean"])
            kind_label = {"adv": "क्रियाविशेषण (Adverb)", "num": "सङ्ख्या (Number)", "pron": "सर्वनाम (Pronoun)"}[tok["kind"]]
            lines_e.append(
                f"- **`{tok['clean']}`** ({kind_label} · मूल: `{tok['base']}`): "
                f"**{tok['ne']}** ({tok['en']}) — {tok['role']}"
            )
    else:
        key_nouns = []
        seen_n = set()
        for tok in parsed:
            if tok["kind"] == "noun" and tok["clean"] not in seen_n:
                seen_n.add(tok["clean"])
                key_nouns.append(tok)
        lines_e.append(
            "यो वाक्यमा छुट्टै क्रियाविशेषण (adverb) वा सङ्ख्या प्रयोग भएको छैन; वाक्यको मुख्य अर्थ यी शब्दहरूले बनाउँछन्:"
        )
        for tok in key_nouns[:5]:
            lines_e.append(
                f"- **`{tok['clean']}`** (मूल: `{tok['base']}`): **{tok['ne']}** ({tok['en']}) — {tok['role']}"
            )

    # Section F
    flow_parts = [f"`{t['clean']}` ({t['ne']})" for t in parsed]
    lines_f = [
        "### F. वाक्यको बनोट (Sentence Structure)",
        "",
        "कोरियन भाषा **SOV (विषय – कर्म/विवरण – मुख्य क्रिया)** क्रममा चल्छ, जुन नेपाली वाक्य क्रमसँग नजिक छ:",
        "",
        " + ".join(flow_parts),
        "",
        f"वाक्यको मुख्य निष्कर्ष वा क्रिया सधैं अन्त्य **`{parsed[-1]['clean']}`** मा बस्छ।",
    ]

    # Section G
    lines_g = ["### G. Grammar Rules (व्याकरणका नियमहरू)", ""]
    for gid in seen_g:
        g = GRAMMARS[gid]
        lines_g.extend([
            f"- {g['title']}",
            f"  - **बनाउने नियम:** {g['base']}",
            f"  - **प्रयोग:** {g['usage']}",
            f"  - **सामान्य गल्ती र सुधार:** {g['mistake']}",
        ])

    # Section H
    core_words = ", ".join(f"`{t['base'].split('+')[0].split('→')[0].strip()}` ({t['ne']})" for t in parsed[:5])
    steps_h = [
        "### H. वाक्य बनाउने चरणहरू",
        "",
        f"1. मुख्य शब्दहरू छान्ने: {core_words}।",
    ]
    step_num = 2
    if particle_order:
        p_toks = ", ".join(
            f"`{t['clean']}`"
            for t in parsed
            if any(pid in particle_order for pid in t["p_ids"])
        )
        if p_toks:
            steps_h.append(
                f"{step_num}. नाम र समय/स्थान शब्दहरूमा सही विभक्ति (particle) जोड्ने: {p_toks}।"
            )
            step_num += 1
    if seen_pred:
        pred_parts = []
        for prid, used_toks in seen_pred.items():
            dform = prid.split("_")[0]
            pred_parts.append(f"`{dform}` → `{used_toks[0]}`")
        steps_h.append(
            f"{step_num}. क्रिया/विशेषणलाई सन्दर्भ र काल अनुसार रूप परिवर्तन गर्ने: {', '.join(pred_parts)}।"
        )
        step_num += 1
    steps_h.append(f"{step_num}. सबै भागलाई सही SOV क्रममा जोडेर अन्त्यमा विनम्र स्वरमा बोल्ने।")
    steps_h.append(f"{step_num + 1}. **अन्तिम वाक्य:** `{ko}`")

    # Section I
    collected_ex = []
    seen_ex_ko = {ko.rstrip(".?! ")}
    for gid in seen_g:
        for ex_ko, ex_ne, ex_en in GRAMMARS[gid]["examples"]:
            k_norm = ex_ko.rstrip(".?! ")
            if k_norm not in seen_ex_ko:
                seen_ex_ko.add(k_norm)
                collected_ex.append((ex_ko, ex_ne, ex_en))
            if len(collected_ex) >= 3:
                break
        if len(collected_ex) >= 3:
            break
    if len(collected_ex) < 2:
        for ex_ko, ex_ne, ex_en in GRAMMARS["ayo_eoyo"]["examples"] + GRAMMARS["hamnida"]["examples"]:
            k_norm = ex_ko.rstrip(".?! ")
            if k_norm not in seen_ex_ko:
                seen_ex_ko.add(k_norm)
                collected_ex.append((ex_ko, ex_ne, ex_en))
            if len(collected_ex) >= 2:
                break

    lines_i = ["### I. थप उदाहरणहरू", ""]
    for ex_ko, ex_ne, ex_en in collected_ex[:3]:
        lines_i.append(f"- **{ex_ko}** — {ex_ne} ({ex_en})")

    sections = [
        "\n".join(lines_a),
        "\n".join(lines_b),
        "\n".join(lines_c),
        "\n".join(lines_d),
        "\n".join(lines_e),
        "\n".join(lines_f),
        "\n".join(lines_g),
        "\n".join(steps_h),
        "\n".join(lines_i),
    ]
    return "\n\n---\n\n".join(sections)


def main():
    batch_files = sorted(glob.glob(os.path.join(BATCH_DIR, "batch_*.json")))
    assert len(batch_files) == 11, f"Expected 11 batch files, found {len(batch_files)}"

    combined = []
    seen_ids = set()
    seen_korean = set()

    for path in batch_files:
        fname = os.path.basename(path)
        is_legacy_weak = any(
            tag in fname for tag in ("batch_08", "batch_09", "batch_10", "batch_11")
        )
        with open(path, encoding="utf-8") as f:
            entries = json.load(f)

        for entry in entries:
            sid = entry["id"].strip()
            assert sid not in seen_ids, f"Duplicate ID: {sid}"
            seen_ids.add(sid)

            if not is_legacy_weak:
                out = {
                    "id": sid,
                    "level": entry.get("level", "Beginner").strip() or "Beginner",
                    "korean": entry["korean"].strip(),
                    "english": entry["english"].strip(),
                    "nepali": entry["nepali"].strip(),
                    "markdown": entry["markdown"].strip(),
                }
            else:
                merged = dict(entry)
                if sid in REWRITES:
                    rw = REWRITES[sid]
                    merged["level"] = rw["level"]
                    merged["korean"] = rw["korean"]
                    merged["english"] = rw["english"]
                    merged["nepali"] = rw["nepali"]
                md = build_rich_markdown(merged)
                out = {
                    "id": sid,
                    "level": merged.get("level", "Beginner").strip() or "Beginner",
                    "korean": merged["korean"].strip(),
                    "english": merged["english"].strip(),
                    "nepali": merged["nepali"].strip(),
                    "markdown": md,
                }

            # Validation assertions per entry
            assert list(out.keys()) == ["id", "level", "korean", "english", "nepali", "markdown"]
            ko_norm = re.sub(r"[\s.,!?;:\"'`()\[\]{}~…·—–\-“”‘’]", "", out["korean"])
            assert ko_norm not in seen_korean, f"Duplicate Korean sentence {sid}: {out['korean']}"
            seen_korean.add(ko_norm)
            assert len(out["korean"].split()) >= 4, f"Fragment {sid}: {out['korean']}"
            for bad in ("/", "=", "○○"):
                assert bad not in out["korean"], f"Bad char '{bad}' in {sid}: {out['korean']}"
            assert "नाम वा सहायक पद" not in out["markdown"], f"Placeholder in {sid}"
            for sec in ("### A.", "### B.", "### C.", "### D.", "### E.", "### F.", "### G.", "### H.", "### I."):
                assert sec in out["markdown"], f"Missing {sec} in {sid}"
            assert "| शब्द |" in out["markdown"], f"Missing vocab table in {sid}"
            # Verify no broken 6+ column table lines
            for line in out["markdown"].splitlines():
                if line.startswith("|") and not line.startswith("|---"):
                    cols = line.strip("|").split("|")
                    assert len(cols) == 5, f"Broken table row in {sid}: {line}"

            combined.append(out)

    assert len(combined) == 220, f"Expected 220 entries, got {len(combined)}"

    with open(OUT_FILE, "w", encoding="utf-8") as f:
        json.dump(combined, f, ensure_ascii=False, indent=2)
        f.write("\n")

    print(f"Successfully wrote {len(combined)} validated entries to {OUT_FILE}")
    print(f"Size: {os.path.getsize(OUT_FILE):,} bytes")


if __name__ == "__main__":
    main()
