#!/usr/bin/env python3
"""
Coleta as métricas DORA do CampusGigs a partir do próprio repositório.

Requisitos: git (clone completo, sem --depth) e gh autenticado (gh auth login).
Uso, na raiz do repositório:

    python3 docs/scripts/dora.py --desde 2026-11-01 --ate 2026-11-30

Definições (acordo-de-processo.md, seção 9):
- Implantação: merge de PR na main com o CI verde.
- Tempo de espera da mudança (lead time for changes): do primeiro commit do PR até o merge.
- Taxa de falha de mudança: implantações cujo CI na main ficou vermelho.
- Tempo de recuperação: do primeiro CI vermelho na main até o próximo CI verde na main.
"""
import argparse
import json
import statistics
import subprocess
from datetime import datetime, timedelta


def run(cmd):
    return subprocess.run(cmd, check=True, capture_output=True, text=True).stdout


def parse(ts):
    return datetime.fromisoformat(ts.replace("Z", "+00:00"))


def fmt(delta):
    minutes = delta.total_seconds() / 60
    if minutes < 60:
        return f"{minutes:.0f} min"
    if minutes < 60 * 24:
        return f"{minutes / 60:.1f} h"
    return f"{minutes / 60 / 24:.1f} dias"


def first_commit_date(merge_sha):
    """Data de autoria do commit mais antigo trazido pelo merge (segundo pai)."""
    out = run(["git", "log", "--format=%aI", f"{merge_sha}^1..{merge_sha}^2"]).split()
    return parse(out[-1]) if out else None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--desde", required=True, help="AAAA-MM-DD (inclusive)")
    ap.add_argument("--ate", required=True, help="AAAA-MM-DD (inclusive)")
    args = ap.parse_args()
    start = parse(args.desde + "T00:00:00-03:00")
    end = parse(args.ate + "T23:59:59-03:00")

    prs = json.loads(run([
        "gh", "pr", "list", "--state", "merged", "--base", "main", "--limit", "200",
        "--json", "number,title,createdAt,mergedAt,mergeCommit",
    ]))
    prs = [p for p in prs if start <= parse(p["mergedAt"]) <= end]
    prs.sort(key=lambda p: p["mergedAt"])

    print(f"# Métricas DORA — {args.desde} a {args.ate}\n")

    # 1. Frequência de implantação
    print("## Frequência de implantação\n")
    print(f"Implantações (merges na main): **{len(prs)}**\n")
    weeks = {}
    for p in prs:
        d = parse(p["mergedAt"]).astimezone(start.tzinfo).date()
        monday = d - timedelta(days=d.weekday())
        weeks[monday] = weeks.get(monday, 0) + 1
    week = start.date() - timedelta(days=start.date().weekday())
    print("| Semana (início) | Implantações |\n|---|---|")
    while week <= end.date():
        print(f"| {week.strftime('%d/%m')} | {weeks.get(week, 0)} |")
        week += timedelta(days=7)
    days = sorted({parse(p['mergedAt']).astimezone(start.tzinfo).date() for p in prs})
    print(f"\nDias com implantação: {len(days)} ({', '.join(d.strftime('%d/%m') for d in days)})\n")

    # 2. Tempo de espera da mudança
    print("## Tempo de espera da mudança (primeiro commit → merge)\n")
    print("| PR | Título | Primeiro commit | Merge | Tempo |\n|---|---|---|---|---|")
    leads = []
    for p in prs:
        first = first_commit_date(p["mergeCommit"]["oid"])
        merged = parse(p["mergedAt"])
        lead = merged - first
        leads.append(lead)
        print(f"| #{p['number']} | {p['title']} | {first.astimezone(start.tzinfo):%d/%m %H:%M} "
              f"| {merged.astimezone(start.tzinfo):%d/%m %H:%M} | {fmt(lead)} |")
    if leads:
        secs = sorted(x.total_seconds() for x in leads)
        q = statistics.quantiles(secs, n=4) if len(secs) > 1 else [secs[0]] * 3
        print(f"\nMediana: **{fmt(timedelta(seconds=statistics.median(secs)))}** · "
              f"Q1: {fmt(timedelta(seconds=q[0]))} · Q3: {fmt(timedelta(seconds=q[2]))} · "
              f"Mínimo: {fmt(timedelta(seconds=secs[0]))} · Máximo: {fmt(timedelta(seconds=secs[-1]))} · "
              f"Média: {fmt(timedelta(seconds=statistics.mean(secs)))}\n")

    # 3 e 4. Taxa de falha de mudança e tempo de recuperação (CI da main)
    runs = json.loads(run([
        "gh", "run", "list", "--branch", "main", "--event", "push", "--workflow", "ci.yml",
        "--limit", "200", "--json", "conclusion,createdAt,headSha,displayTitle,url",
    ]))
    runs = [r for r in runs if start <= parse(r["createdAt"]) <= end]
    runs.sort(key=lambda r: r["createdAt"])
    failed = [r for r in runs if r["conclusion"] == "failure"]
    print("## Taxa de falha de mudança\n")
    print(f"Execuções do CI na main: {len(runs)} · com falha: {len(failed)} · "
          f"taxa: **{(len(failed) / len(runs) * 100 if runs else 0):.0f}%**\n")
    for r in failed:
        print(f"- falha: {r['displayTitle']} ({r['createdAt']}) {r['url']}")

    print("\n## Tempo de recuperação\n")
    if not failed:
        print("Nenhuma falha na main no período: não há recuperação a medir.\n")
    i = 0
    while i < len(runs):
        if runs[i]["conclusion"] == "failure":
            broke = parse(runs[i]["createdAt"])
            j = i + 1
            while j < len(runs) and runs[j]["conclusion"] != "success":
                j += 1
            if j < len(runs):
                print(f"- {runs[i]['displayTitle']}: recuperado em "
                      f"**{fmt(parse(runs[j]['createdAt']) - broke)}** ({runs[j]['displayTitle']})")
            else:
                print(f"- {runs[i]['displayTitle']}: ainda não recuperado")
            i = j
        i += 1


if __name__ == "__main__":
    main()
