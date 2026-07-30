# PDMBB-8898: Large Agency Dispatch (2000 Contacts) — Delivery Artifacts Summary

**Date:** July 16, 2026  
**Initiative:** PDMBB-8898  
**Scope:** Provisioning component (REST APIs, service layer, validation)

---

## 📦 Delivered Artifacts

### 1. **Design Document** (Stakeholder Review)
**File:** `docs/PDMBB-8898-PROVISIONING-DESIGN.md`

**Contents:**
- Executive summary
- High-level design (HLD) with component diagrams
- Low-level design (LLD) with code snippets
- Feature gate logic (largeAgencyDispatch bit)
- Effective limit resolver algorithm
- Testing strategy (unit, integration, performance, regression)
- Deployment & rollout plan (4 phases: A–D)
- Risk analysis & mitigations
- 3 critical stakeholder decisions required

**Use:** Circulate to all reviewers in Phase 1. Decisions required before Phase B.

---

### 2. **QA Test Acceptance Matrix** (Execution & Acceptance)
**File:** `docs/PDMBB-8898-QA-TEST-MATRIX.md`

**Contents:**
- 49 test cases (TC-001 through TC-049) organized by section:
  - Section 1: Feature enable/disable (TC-001–003)
  - Section 2: Contact assignment / bulk (TC-004–014)
  - Section 3: WDS retrieval (TC-015–022)
  - Section 4: Emergency destination (TC-023–027)
  - Section 5: Integration & end-to-end (TC-028–032)
  - Section 6: Error handling (TC-033–039)
  - Section 7: Performance benchmarks (TC-040–044)
  - Section 8: Regression testing (TC-045–049)
- Minimum pass criteria (MVP subset)
- Execution timeline (Phase B, C, D)

**Use:** QA team uses for test planning & execution. Sign-off = acceptance.

---

### 3. **Executable Test Script** (End-to-End Validation)
**File:** `PDMBB-8898-large-agency-test.sh` (bash script)

**Features:**
- Standalone bash shell script (no dependencies except curl + jq)
- Executes all 5 key workflow steps:
  1. Enable largeAgencyDispatch bit
  2. Assign 2000 contacts (batch 1–4)
  3. Retrieve contact list (WDS path)
  4. Configure emergency destination
  5. Query emergency mappings
- Colored output (info/success/error/warn)
- Generates request JSONs automatically
- Configurable host/corp ID/MDNs

**Usage:**
```bash
bash PDMBB-8898-large-agency-test.sh --host=http://localhost:8080

# Or with defaults:
bash PDMBB-8898-large-agency-test.sh
```

**Use:** Quick smoke test / PoC validation before Phase B integration tests.

---

### 4. **API Reference & Curl Examples** (Developer Handbook)
*Embedded in this doc + above test script*

**Coverage:**
- 7 core APIs with full curl examples:
  1. `POST /updateCorpAdminFS` — Enable/disable large agency
  2. `POST /modifySubscriberContacts` — Bulk assign contacts
  3. `POST /getSubsContactList` — Dispatcher WDS retrieval
  4. `POST /getSubscSpecificContactList` — CAT verification
  5. `POST /setSubsEmergencyAttributes` — Configure emergency dest
  6. `POST /getUserEmergDest` — Query emergency mappings
  7. `POST /getSubsEmergencyAttributes` — Verify emergency config

**Each includes:**
- Endpoint path
- Request body template (with all required fields)
- Expected response (success + error cases)
- Key response fields to validate
- Command-line flags / environment variables

---

## 🎯 How to Use These Artifacts

### For **Design Review** (Stakeholders)
1. Read `PDMBB-8898-PROVISIONING-DESIGN.md` sections 1–5 (Executive through LLD)
2. Focus on:
   - Section 3: Requirements (what must happen)
   - Section 4: HLD (what components change)
   - Section 9: Stakeholder Decisions (3 decisions needed)
3. Schedule review meeting; capture decisions in sign-off table (§12)
4. Proceed to Phase B only after all decisions approved

### For **QA / Test Planning**
1. Read `PDMBB-8898-QA-TEST-MATRIX.md`
2. Identify **minimum pass criteria** (§ Acceptance Criteria Summary)
3. Map to your test environment:
   - 49 test cases → prioritize by risk (sections 1-2 high-risk, section 8 must-verify)
   - Use Pass/Fail checkboxes to track execution
4. Execute phases: B (integration) → C (pilot) → D (GA)
5. Update `docs/PDMBB-8898-QA-TEST-MATRIX.md` with results; sign-off when done

### For **Developers** (Implementation)
1. Read `PDMBB-8898-PROVISIONING-DESIGN.md` section 5 (LLD)
2. Implement:
   - New class: `KnEffectiveContactLimitResolver` (lines 5.1)
   - Updates to `KnCorpContactMgmtService.modifySubscriberContacts()` (5.2)
   - Updates to `KnCorpContactMgmtXDMDelegator.getSpecificContactList()` (5.3)
   - Response population changes in `KnReqResPopulationUtil` (5.3)
3. Ensure backward compatibility (section 5.6)
4. Unit test skeleton provided in section 6.1

### For **Performance Team**
1. Review section 6.3 (Performance tests) in design doc
2. Use test matrix TC-040–044 as acceptance criteria
3. Set baselines during Phase B; track regression during Phase C–D
4. Alert on: mean latency > 500ms, p95 > 1000ms, error rate > 0.5%

### For **SRE / Deployment**
1. Review deployment plan (section 7 in design doc)
2. Create runbook based on 4 phases (A–D)
3. Rollback criteria (section 7.2): Error rate >2%, latency spike >1000ms, etc.
4. Staging checklist (section 7.3): DB migration, feature flags, alerting

---

## 📊 Key Metrics & SLAs

| Metric | Target | Definition |
|--------|--------|-----------|
| **Contact Retrieval Latency** | ≤500ms p95 | Time from request to full response (2000 contacts) |
| **Bulk Assign Latency** | ≤15s per batch (500 contacts) | Single `/modifySubscriberContacts` call |
| **Error Rate** | <0.5% | 5xx errors / total provisioning API calls |
| **Feature Adoption** | >80% eligible dispatchers within 3 months | Dispatchers with `largeAgencyDispatch=1` |
| **Regression** | 0 regressions on 1000-contact path | Test pass rate ≥99% for existing flows |
| **Emergency Destination Query** | <200ms | Single-user emergency attribute lookup |

---

## 🔄 Workflow: Design → Build → Test → Deploy

```
┌─────────────────────────────────────────────────────────────┐
│ PHASE A: Design Review (This Week)                          │
├─────────────────────────────────────────────────────────────┤
│ 1. Stakeholders read PDMBB-8898-PROVISIONING-DESIGN.md      │
│ 2. Decisions made (§9: 3 decisions)                          │
│ 3. Sign-off collected (§12)                                 │
│ 4. Proceed to Phase B if approved                           │
└─────────┬───────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│ PHASE B: Implementation + Integration Testing (Sprint +1–2) │
├─────────────────────────────────────────────────────────────┤
│ 1. Dev builds LLD (KnEffectiveContactLimitResolver, etc.)   │
│ 2. Unit tests cover (section 6.1 TCs)                       │
│ 3. QA runs integration tests (TC-001–027)                   │
│ 4. Perf team baseline (TC-040–044)                          │
│ 5. Backward compat verified (TC-045–049)                    │
│ 6. All PASS → proceed to Pilot                             │
└─────────┬───────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│ PHASE C: Pilot (Week +8, Real Traffic 1–2 Regions)         │
├─────────────────────────────────────────────────────────────┤
│ 1. Deploy to 1–2 prod regions (opt-in users)                │
│ 2. Monitor metrics (error rate, latency, adoption)          │
│ 3. QA runs end-to-end tests (TC-028–032)                    │
│ 4. If <1% error rate + SLA met → proceed to GA              │
│ 5. Else: analyze, fix, re-test                              │
└─────────┬───────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────┐
│ PHASE D: General Availability (Week +10, Full Rollout)      │
├─────────────────────────────────────────────────────────────┤
│ 1. Gradual rollout: 25% → 50% → 100% of prod               │
│ 2. Full test suite runs (all 49 TCs)                        │
│ 3. Metrics monitored continuously                           │
│ 4. Rollback plan ready (section 7.2 criteria)               │
│ 5. Declare GA when 100% deployed + stable >72h              │
└──────────────────────────────────────────────────────────────┘
```

---

## 🚨 Critical Path Items (Blocking)

| Item | Owner | Due | Status |
|------|-------|-----|--------|
| **DECISION-1:** Effective limit = 2000 hard-coded? | Product Owner | Before Phase B | 🔴 |
| **DECISION-2:** Emergency non-contact visibility owner? | MCPPT Domain Owner | Before Phase C | 🔴 |
| **DECISION-3:** Feature bit cache TTL = 5 minutes? | Eng Lead | Code review | 🔴 |
| Design review sign-off (§12) | All stakeholders | Before Phase B | 🔴 |
| LLD implementation + unit tests | Dev team | Sprint +1 | 🟡 |
| Integration test completion | QA team | Sprint +2 | 🟡 |
| Performance baseline | Perf team | Sprint +2 | 🟡 |

---

## 📋 Quick Reference Checklist

### Before starting Phase B:
- [ ] All stakeholders reviewed design doc (`PDMBB-8898-PROVISIONING-DESIGN.md`)
- [ ] 3 decisions made & documented (§9)
- [ ] Sign-off collected (§12)
- [ ] QA reviewed test matrix (`PDMBB-8898-QA-TEST-MATRIX.md`)
- [ ] Perf team confirmed SLA targets
- [ ] SRE reviewed deployment plan (section 7)

### Before starting Phase C (Pilot):
- [ ] Phase B all tests PASS (minimum criteria)
- [ ] Code reviewed & merged
- [ ] Performance baselines established
- [ ] Backward compat verified
- [ ] Deployment runbook ready
- [ ] Alerting configured in prod

### Before GA:
- [ ] Pilot metrics show <1% error rate
- [ ] Contact retrieval latency ≤500ms p95
- [ ] All 49 test cases passing
- [ ] Rollback plan tested
- [ ] Stakeholder sign-off on metrics

---

## 📞 Contacts & Escalation

| Role | Contact | Scope |
|------|---------|-------|
| **Design Owner** | TBD | Provisioning design decisions |
| **Implementation Lead** | TBD | LLD coding, merging |
| **QA Lead** | TBD | Test execution, acceptance |
| **Product Owner** | TBD | Feature scope, SLA approval |
| **SRE Lead** | TBD | Deployment, rollback, monitoring |

---

## 📚 Document Versions

| Document | Version | Last Updated | Status |
|----------|---------|--------------|--------|
| `PDMBB-8898-PROVISIONING-DESIGN.md` | 1.0 | July 16, 2026 | 🔴 **Pending Review** |
| `PDMBB-8898-QA-TEST-MATRIX.md` | 1.0 | July 16, 2026 | 🔴 **Pending Review** |
| `PDMBB-8898-large-agency-test.sh` | 1.0 | July 16, 2026 | ✅ **Ready to run** |

---

## 🎓 How to Host Review Meetings

### Design Review Meeting (60 min)
1. **Opening (5 min):** Recap of user stories, initiative scope
2. **HLD presentation (15 min):** Walk through sections 1–4 of design doc
3. **LLD deep-dive (15 min):** Focus on section 5, code structure
4. **Q&A (15 min):** Open discussion
5. **Decisions (10 min):** Address section 9 (3 decisions with recorded voting)
6. **Next steps (5 min):** Phase B kick-off if approved

### Test Review Meeting (30 min)
1. **Test matrix walkthrough (15 min):** Highlight sections 1–3 (critical tests)
2. **Acceptance criteria (5 min):** Review minimum pass set
3. **Timeline & resource (5 min):** Phase B–D execution plan
4. **Q&A (5 min):** Clarifications

---

## ✅ Delivery Checklist

- [x] Design document (HLD + LLD) created
- [x] QA test matrix (49 test cases) created
- [x] Executable test script (bash) provided
- [x] API reference & curl examples documented
- [x] Stakeholder decision template included
- [x] Deployment/rollback plan detailed
- [x] Risk analysis & mitigations documented
- [x] Performance targets & SLAs defined
- [x] Rollout workflow diagram provided

---

**Prepared for:** Stakeholder Review  
**Next Action:** Distribute documents to reviewers; schedule design review meeting  
**Questions/Feedback:** Comment in design doc; flag blocking decisions

---


