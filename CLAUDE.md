<!-- GENERATED FILE — do not edit directly.
     Edit claude-md.yaml in this repo + platform.yaml in parent,
     then run: python3 ../parent/docs/claude-md/generate.py
     Source: docs/claude-md/template.md + platform.yaml + claude-md.yaml -->

# CLAUDE.md

**Name:** casehub-life

## CaseHub Platform Context

**This repo:** Home and life management — household IoT coordination, health protocols, personal finance, risk classification with oversight gates

**CaseHub** is a 31-repo Quarkus/Java platform for accountable multi-agent AI systems.
Four tiers:
- **Foundation:** platform, ledger, work, qhorus, eidos, neocortex, connectors, worker, ras, desiredstate, iot, pages, mosaic
- **Orchestration:** engine
- **Integration:** agency, claudony, workers, openclaw, ops, chat-app, casehub-langchain4j
- **Applications:** aml, clinical, devtown, life, drafthouse, quarkmind, soc, fsitrading, scaffold

This repo sits in the **applications** tier.

**Pre-release discipline:**
- Best design is paramount — APIs can change across repos. No backward compatibility constraints.
- Right work in the right repo. Check platform docs first: does this already exist? Is this the right owner?
- Check decisions against the platform for coherence. Don't reinvent what another repo provides.

**Documentation — read via parent, write locally:**

Read all docs — including this repo's — through parent:
- `../parent/docs/INDEX.md` — start here, links to every repo and topic
- `../parent/docs/brief/PLATFORM-BRIEF.md` — full capability catalog
- `../parent/docs/repos/<name>/` — any repo's guides via submodule
- GitHub fallback: `https://raw.githubusercontent.com/casehubio/parent/main/docs/`

Parent aggregates all 31 repos as submodules under `docs/repos/<name>/`.
That includes this repo — don't follow links back into your own repo
through parent; you're already here.

Parent is READ-ONLY. Never commit or write to parent.

Write guide updates to this repo's local copies:
- `docs/guides/consumer-guide.md`
- `docs/guides/contributor-guide.md`

CI syncs local guides into parent's copies automatically.

---

## Project Type

**Type:** java
**Stack:** Java 21 (on Java 26 JVM), Quarkus 3.39.3

---

## Work Tracking

**Issue tracking:** enabled
**Repository:** casehubio/life

All commits reference an issue — `Refs #N` or `Closes #N`. Before implementation,
check for an active issue. If none, run issue-workflow Phase 1 first.

---

## Routing

| Artifact | Destination | Notes |
|----------|-------------|-------|
| adr | project | `docs/adr/` — promoted at epic close |
| specs | project | `docs/specs/` — promoted at epic close |
| blog | project | `docs/blog/` — promoted at work end |
| plans | workspace | stay permanently |
| design journal | workspace | JOURNAL.md stays permanently |
| snapshots | workspace | stay permanently |
| handover | workspace |  |

---

## Documentation Index

| Topic | Document | Section |
|-------|----------|---------|
| Architecture & layer design | `ARC42STORIES.MD` | §4 Solution Strategy, §9.4 Layer Entries |
| LifeTypedCaseHub pattern | `docs/guides/contributor-guide.md` | §Internal Architecture |
| Ledger integration | `docs/guides/contributor-guide.md` | §Layer 4 -- Ledger Integration |
| Sentinel heartbeat system | `docs/guides/contributor-guide.md` | §Sentinel Heartbeat System |
| CBR internals | `docs/guides/contributor-guide.md` | §CBR Internals |
| Routing & risk classification | `docs/guides/contributor-guide.md` | §Routing and Risk Classification |
| Persistence architecture | `docs/guides/contributor-guide.md` | §Persistence Architecture |
| Observer pattern | `docs/guides/contributor-guide.md` | §Observer Pattern |
| OpenClaw integration | `docs/guides/contributor-guide.md` | §OpenClaw Integration |
| Commitment strategies | `docs/guides/contributor-guide.md` | §Commitment Strategy Hierarchy |
| Domain model & capability tags | `docs/guides/consumer-guide.md` | §What It Owns |
| CasePlanModels | `docs/guides/consumer-guide.md` | §CasePlanModels |
| REST APIs | `docs/guides/consumer-guide.md` | §REST APIs |
| Household permission topology | `docs/guides/consumer-guide.md` | §Household Permission Topology |
| Visibility policy SPIs | `docs/guides/consumer-guide.md` | §Visibility Policy SPIs |
| Frontend — life-ui | `docs/guides/consumer-guide.md` | §Frontend -- life-ui |
| Event infrastructure | `docs/guides/contributor-guide.md` | §Event Infrastructure |
| Life deep-dive | `../parent/docs/repos/casehub-life.md` | — |

---

## Build & Test

```bash
mvn install -pl api                      # install api first (required)
mvn install                              # full build
mvn test -pl app -Dtest=ClassName        # single test class
npm run dev --prefix life-ui             # frontend dev (proxies to 127.0.0.1:8080)
```

**GitHub Packages:** `server-id: github` at `https://maven.pkg.github.com/casehubio/*`

**Use `mvn` not `./mvnw`** — wrapper not configured.

**Multi-module scoping:** `-pl <module> -am`. With `-Dtest=ClassName`, add `-Dsurefire.failIfNoSpecifiedTests=false`.

**Versions:** Quarkus `3.39.3`, casehub `0.4-SNAPSHOT`. Bump together across all repos.

---

## Application Layer Rule

This is an application, not a framework. If the capability requires knowledge of
household domains, health protocols, personal finance rules, or family obligation
tracking, it belongs here. If it is purely about cases, commitments, trust, or
audit records, it belongs in the foundation.


---

## Critical Gotchas

These cause silent failures — read before making changes in the relevant area.

- **`JpaLedgerEntryRepository` and `JpaActorTrustScoreRepository` must be in `selected-alternatives`.** The `@Default` beans are silent no-ops — ledger writes and trust reads silently do nothing without these.
- **`casehub.work.sla.breach-policy=life-sla-breach` required in both main and test properties.** Default is `"no-op"` which silently disables all SLA escalation.
- **Extend `JpaLedgerEntry`, not `LedgerEntry`.** `LedgerEntry` is `@MappedSuperclass` — extending it directly duplicates columns.
- **Ledger subclass entities must be in `io.casehub.life.app.ledger`, not sub-packages of `io.casehub.life.app.entity`.** Quarkus prefix-matches packages to PUs — wrong package causes cross-PU association errors.
- **`io.casehub.ledger.model` must be in qhorus PU packages.** This is engine-ledger's entity package. Without it: `Unknown entity type 'WorkerDecisionEntry'`.
- **Never use `@InjectMock` for beans used in `configureCase()` or `augment()`.** Mockito CDI proxy reset triggers Quarkus restart, failing all subsequent test classes. Use `TestLifeOpenClawChatModelFactory` instead.
- **WorkItem template seeding in tests must set `tenancyId`.** V35 adds NOT NULL — missing tenancyId causes silent constraint violations.
- **`@TestSecurity` does NOT populate `CurrentPrincipal.groups()`.** Inject `FixedCurrentPrincipal` and call `setGroups()` — without this, visibility filters silently return empty results.

---

## IntelliJ MCP Tools

Two servers available: `mcp__intellij__*` and `mcp__intellij-index__*`. Prefer IntelliJ over Bash for all code navigation. Check availability at session start.


---

## Writing Style Guide

Blog and diary entries: load `~/claude-workspace/writing-styles/blog-technical.md` before drafting.
