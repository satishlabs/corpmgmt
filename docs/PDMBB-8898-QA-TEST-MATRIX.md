# PDMBB-8898 Large Agency Dispatch — QA Test Acceptance Matrix

**Initiative:** PDMBB-8898  
**Module:** Provisioning (REST API + Service)  
**Test Date:** TBD  
**Test Owner:** QA Lead  

---

## Test Execution Matrix

### SECTION 1: Feature Enable/Disable

#### TC-001: Enable largeAgencyDispatch bit for dispatcher

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-001** | Enable large agency for dispatcher | Dispatcher registered in system | 1. Call `POST /updateCorpAdminFS` with `largeAgencyDispatch="1"` for dispatcher MDN 2. Query DB to verify bit persisted | Response code = 0000; DB shows bit = 1 | ☐ | QA to run |
| **TC-002** | Disable large agency for dispatcher | Dispatcher has `largeAgencyDispatch=1` | 1. Call `POST /updateCorpAdminFS` with `largeAgencyDispatch="0"` 2. Verify bit change | Response code = 0000; DB shows bit = 0 | ☐ | Cleanup before next batch |
| **TC-003** | Enable for multiple dispatchers in bulk | 5 test dispatchers | 1. Call `/updateCorpAdminFS` with array of 5 MDNs, all set to "1" | Response code = 0000; All 5 bits persisted | ☐ | Batch mode test |

---

### SECTION 2: Contact Assignment (Bulk)

#### TC-004 to TC-008: Assign 2000 contacts in 4 batches

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-004** | Assign batch 1 (500 contacts) | Dispatcher has `largeAgencyDispatch=1` | 1. Generate 500 unique test MDNs (1555000001 to 1555000500) 2. Call `POST /modifySubscriberContacts` with addedMdnList 3. Check DB | Response code = 0000; Batch persisted in DB | ☐ | Baseline latency |
| **TC-005** | Assign batch 2 (500 contacts) | Batch 1 complete | Same as TC-004 for MDNs 501–1000 | Response code = 0000; Total 1000 in DB | ☐ | Latency trending |
| **TC-006** | Assign batch 3 (500 contacts) | Batch 2 complete | Same as TC-004 for MDNs 1001–1500 | Response code = 0000; Total 1500 in DB | ☐ | Latency trending |
| **TC-007** | Assign batch 4 (500 contacts) | Batch 3 complete | Same as TC-004 for MDNs 1501–2000 | Response code = 0000; Total 2000 in DB | ☐ | Final latency check |
| **TC-008** | Reject addition beyond 2000 | Dispatcher has 2000 contacts + `largeAgencyDispatch=1` | 1. Try to add 1 more contact (MDN 1555002001) | Response code = error (contact limit exceeded) | ☐ | Upper boundary test |

#### TC-009 to TC-011: Batch size constraints

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-009** | Reject batch > maxContactsPerRequest | Dispatcher initialized | 1. Try to add 1000 contacts in single `/modifySubscriberContacts` call | Response code = error (batch size exceeded); suggest batching | ☐ | `maxContactsPerRequest` typically ~500 |
| **TC-010** | Accept exactly maxContactsPerRequest | Dispatcher initialized | 1. Add exactly ~500 (or configured max) contacts | Response code = 0000 | ☐ | Upper boundary OK |
| **TC-011** | Duplicate MDN rejection | Dispatcher initialized | 1. Add 500 unique MDNs 2. Retry add with 50 duplicates in batch | Response code = error (duplicates detected) | ☐ | Validation robustness |

#### TC-012 to TC-014: Backward compatibility (1000-limit)

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-012** | 1000-limit enforced for non-large-agency | Dispatcher has `largeAgencyDispatch=0` (or unset) | 1. Try to add 1100 contacts via 2 batches of 550 each 2. Check rejection | 2nd batch rejected; total ≤ 1000 persisted | ☐ | Backward compat critical |
| **TC-013** | 900 existing contacts, 1000-limit subscriber | Dispatcher has 900 contacts, `largeAgencyDispatch=0` | 1. Try to add 200 more | Accepted, total 1100 → ERROR (limit exceeded at 1000) | ☐ | Real-world scenario |
| **TC-014** | Remove then re-add (1000-limit) | 1000-contact subscriber | 1. Remove 200 contacts 2. Add 200 new contacts | Success: 1000 total (same limit, not 800+200) | ☐ | Limit stays enforced |

---

### SECTION 3: Contact Retrieval (Dispatcher WDS)

#### TC-015 to TC-019: WDS contact list retrieval

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-015** | Retrieve full 2000 contacts (WDS) | Dispatcher: 2000 contacts + `largeAgencyDispatch=1` | 1. Call `POST /getSubsContactList` with `clientType="11"` (WCSR) 2. Inspect response | `totalContacts="2000"`; `maxContactsLimitFlag="-1"` (not truncated); all 2000 MDNs in response array | ☐ | **Critical** — WDS address book visibility |
| **TC-016** | Latency baseline (2000 contacts) | Same as TC-015 | 1. Measure round-trip time (RTT) from request to response | RTT ≤ 500ms p95 (or per SLA baseline) | ☐ | Performance baseline |
| **TC-017** | Retrieve 1000 contacts (1000-limit) | Dispatcher: 1000 contacts + `largeAgencyDispatch=0` | 1. Call `POST /getSubsContactList` with `clientType="11"` 2. Inspect response | `totalContacts="1000"`; `maxContactsLimitFlag="-1"` | ☐ | Backward compat retrieval |
| **TC-018** | CAT retrieval same as WDS | Dispatcher: 2000 contacts + `largeAgencyDispatch=1` | 1. Call `POST /getSubscSpecificContactList` (CAT, `clientType="14"`) | `totalContacts="2000"`; same 2000 MDNs as WDS | ☐ | CAT verification view |
| **TC-019** | Mixed traffic: login + list retrieval | Dispatcher with 2000 contacts | 1. Concurrent: 10 WDS devices login + fetch contact list 2. Monitor latency + errors | All requests succeed; latency < 1000ms p95; error rate ≤ 0.5% | ☐ | Stress scenario |

#### TC-020 to TC-022: Pagination/truncation logic

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-020** | Truncation flag when at limit | Dispatcher: **exactly** 2000 contacts + `largeAgencyDispatch=1` | Call retrieval API | `maxContactsLimitFlag="-1"` (OK, not truncated) | ☐ | Edge case: at limit but not over |
| **TC-021** | List pagination (if supported) | Dispatcher: 2000 contacts | 1. Call with `nextToken=0`, `fetchSize=500` 2. Iterate 4 times | Each call returns 500; 4th returns final batch; no truncation | ☐ | Future pagination support |
| **TC-022** | Fetch size constraint | Dispatcher: 2000 contacts | 1. Try to fetch 3000 in one request | Capped at 2000 or resp. limit; `maxContactsLimitFlag="1"` if truncated | ☐ | Over-request rejection |

---

### SECTION 4: Emergency Destination Provisioning

#### TC-023 to TC-027: Emergency destination setup

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-023** | Configure emergency destination for non-contact | Dispatcher registered + emergency user (not in contact list) | 1. Call `POST /setSubsEmergencyAttributes` for emergency user with `emergDestType="2"` (CAT-configured) and `priDestination=dispatcher_mdn` | Response code = 0000; emergency destination persisted | ☐ | **Critical** — non-contact emergency flow |
| **TC-024** | Query which users → dispatcher | Dispatcher MDN + emergency config complete | 1. Call `POST /getUserEmergDest` with `emergDestType="2"` and `emergDest=dispatcher_mdn` | Response contains emergency user MDN in array | ☐ | Verify mapping |
| **TC-025** | Get emergency attributes for user | Same setup as TC-023 | 1. Call `POST /getSubsEmergencyAttributes` for emergency user | Response includes `priDestination=dispatcher_mdn`; confirms config | ☐ | Retrieval validation |
| **TC-026** | Multiple emergency users → same dispatcher | 5 emergency users configured for same dispatcher | 1. Call `POST /getUserEmergDest` | Response array has ≥ 5 users | ☐ | Many-to-one mapping |
| **TC-027** | Clear emergency destination (set to "0") | Emergency user has destination set | 1. Call `POST /setSubsEmergencyAttributes` with `emergInitPermission="0"` | Response = 0000; user disappears from `getUserEmergDest` | ☐ | Cleanup / disable |

---

### SECTION 5: Integration & Mixed Scenarios

#### TC-028 to TC-032: End-to-end flows

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-028** | Full flow: enable + assign + retrieve | Dispatcher initialized | 1. `/updateCorpAdminFS` (enable) 2. 4× `/modifySubscriberContacts` (assign 2000) 3. `/getSubsContactList` (retrieve) | All 3 APIs succeed; final response shows 2000 contacts; `maxContactsLimitFlag="-1"` | ☐ | **Acceptance criteria** |
| **TC-029** | Full flow: emergency config + query | Non-contact user + dispatcher | 1. `/setSubsEmergencyAttributes` (configure) 2. `/getUserEmergDest` (query) 3. Verify user in result | All succeed; emergency user findable | ☐ | Emergency flow validation |
| **TC-030** | Disable large agency, verify limit drop | Dispatcher: 2000 contacts + `largeAgencyDispatch=1` | 1. Disable bit (`largeAgencyDispatch="0"`) 2. Try to add 1 more contact | Rejected: new total would exceed ~1000; effective limit now 1000 | ☐ | Bit effect verification |
| **TC-031** | Concurrent operations (stress) | 20 dispatchers, mixed configs | 1. Concurrent: enable bit, assign batches, retrieve lists, emergency config 2. Monitor for race conditions / lost updates | Zero lost updates; error rate ≤ 0.5%; latency p95 < 1000ms | ☐ | Load/stress test |
| **TC-032** | Cache invalidation on update | Dispatcher: cached contact list | 1. `/modifySubscriberContacts` adds 100 contacts 2. Immediately `/getSubsContactList` | New contacts visible in response; cache coherent | ☐ | Cache consistency |

---

### SECTION 6: Validation & Error Scenarios

#### TC-033 to TC-039: Error handling

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-033** | Invalid corp ID | Dispatcher initialized | 1. Call `/modifySubscriberContacts` with `corpId="INVALID"` | Response code = error (corp not found); graceful error message | ☐ | Input validation |
| **TC-034** | Empty contact list | Dispatcher initialized | 1. Call with `addedMdnList.value=[]` (empty array) | Response code = error (no contacts provided); clear message | ☐ | Empty request rejection |
| **TC-035** | Malformed JSON | Any | 1. POST invalid JSON (missing required field) | HTTP 400 Bad Request | ☐ | Upstream validation |
| **TC-036** | Duplicate MDN in batch | Dispatcher initialized | 1. Call with 500 unique MDNs + 10 duplicates | Response = error (duplicates in request) | ☐ | Duplicate detection |
| **TC-037** | Subscriber MDN = contact MDN | Dispatcher: 100 contacts | 1. Try to add dispatcher's own MDN as contact | Response = error (subscriber cannot be own contact) | ☐ | Self-addition rejection |
| **TC-038** | Cross-list duplicate (conflict) | Dispatcher: contact in removedList | 1. `/modifySubscriberContacts` with same MDN in both addedMdnList + removedMdnList | Response = error (conflicting operation) | ☐ | Logical consistency |
| **TC-039** | Missing auth token | Any | 1. Call API without `Authorization: Bearer ...` header | Response code = 401 Unauthorized | ☐ | AuthZ validation |

---

### SECTION 7: Performance Benchmarks

#### TC-040 to TC-044: Performance targets

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-040** | Latency: Enable feature bit | Cold cache | 1. `/updateCorpAdminFS` (first time, no cache) 2. Measure RTT | RTT ≤ 300ms | ☐ | Feature update latency |
| **TC-041** | Latency: Retrieve 2000 contacts | Warm cache; indexed DB | 1. `/getSubsContactList` for 2000-contact dispatcher 2. Measure RTT | RTT ≤ 500ms p95 | ☐ | **SLA critical** |
| **TC-042** | Throughput: Bulk assign | 4 batches sequential | 1. Time 4× `/modifySubscriberContacts` (500 each) 2. Total time for 2000 assignments | Total time ≤ 60s (avg 15s/batch) | ☐ | Bulk provisioning speed |
| **TC-043** | Cache hit latency: Repeated retrieval | Warm cache; same dispatcher | 1. Retrieve same contact list 5 times 2. Compare latency trend | Subsequent calls faster (cache hit); < 100ms | ☐ | Cache effectiveness |
| **TC-044** | Emergency query latency | 100 emergency users → dispatcher | 1. `/getUserEmergDest` query 2. Measure response time | Response ≤ 200ms | ☐ | Emergency lookup speed |

---

### SECTION 8: Regression Testing (Backward Compat)

#### TC-045 to TC-049: Ensure 1000-contact path unchanged

| ID | Test Name | Precondition | Test Steps | Expected Result | Pass/Fail | Notes |
|----|-----------|--------------|-----------|-----------------|-----------|-------|
| **TC-045** | 1000-limit subscriber assignment | 1000-contact subscriber (no large-agency bit) | 1. Try to add 100 contacts | Success if total ≤ 1000; error if would exceed | ☐ | Legacy behavior preserved |
| **TC-046** | 1000-limit retrieval latency | 1000 contacts (no large-agency) | 1. Retrieve list 2. Compare latency vs 2000-contact case | Faster or equal (better); ≤ 300ms | ☐ | No regression |
| **TC-047** | Feature disable for large-agency sub | Dispatcher: 2000 contacts + `largeAgencyDispatch=1` | 1. Disable bit 2. Verify limit drops to ~1000 | Effective max now 1000; cannot add more | ☐ | Feature gate works |
| **TC-048** | Existing emergency flows | Non-contact user, standard setup | 1. All 3 emergency APIs (`setSubsEmergencyAttributes`, `getUserEmergDest`, `getSubsEmergencyAttributes`) | All work as before; response format unchanged | ☐ | No breaking changes |
| **TC-049** | CAT admin operations (unchanged) | Any | 1. Calls to CAT-only APIs (`getSubscSpecificContactList`, `updateCorpAdminFS`) | All work identically; response format unchanged | ☐ | API contract preserved |

---

## Acceptance Criteria Summary

### Minimum Pass Criteria (MVP)

Must pass to declare ready for production:
- ✅ **TC-001, TC-002** — Feature bit enable/disable works
- ✅ **TC-004 through TC-007** — All 4 batches (2000 contacts) assign successfully
- ✅ **TC-015** — Dispatcher retrieves full 2000-contact list with flag="-1"
- ✅ **TC-041** — Contact retrieval latency ≤ 500ms p95
- ✅ **TC-023, TC-024** — Emergency destination for non-contact works + queryable
- ✅ **TC-028** — Full end-to-end flow succeeds
- ✅ **TC-045, TC-046** — Backward compat (1000-limit) not regressed

### Risk Mitigation Criteria

Should test before GA to minimize risk:
- ✅ **TC-031** — Concurrent mixed operations (stress)
- ✅ **TC-043** — Cache invalidation / coherence
- ✅ **TC-047** — Feature disable/re-enable toggles effective limit
- ✅ **TC-049** — No breaking API changes

---

## Execution Plan

| Phase | Test Subset | Duration | Owner | Target Date |
|-------|------------|----------|-------|------------|
| **Phase B (Integration)** | TC-001–022 (core provisioning) | 3 days | QA | Sprint +2 |
| **Phase B (Emergency)** | TC-023–027 (emergency flow) | 1 day | QA | Sprint +2 |
| **Phase B (Performance)** | TC-040–044 (perf baseline) | 2 days | Perf Team | Sprint +2 |
| **Phase C (Pilot)** | TC-028–032, TC-045–049 | 3 days | QA | Week +8 |
| **Phase D (GA)** | Full regression (all TCs) | 2 days | QA | Week +10 |

---

## Sign-off

| Role | Name | Date | Approval |
|------|------|------|---------|
| **QA Lead** | TBD | --- | ☐ |
| **Eng Lead** | TBD | --- | ☐ |
| **Product Owner** | TBD | --- | ☐ |

---

**Test Matrix Version:** 1.0  
**Last Updated:** July 16, 2026  
**Next Review:** Post sign-off before Phase B execution  

