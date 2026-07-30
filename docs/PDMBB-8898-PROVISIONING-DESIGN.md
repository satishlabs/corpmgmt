# PDMBB-8898: Large Agency Dispatch (2000 Contacts) — Provisioning Design Document

**Initiative:** PDMBB-8898  
**Component:** Provisioning (REST API + Service Layer)  
**Date:** July 16, 2026  
**Status:** Design Review  
**Stakeholders:** Provisioning Team, CAT/WDS Integration, MCPTT Domain Owner, QA, SRE, Product Owner  

---

## 1. Executive Summary

This document defines the provisioning design changes required to support **Large Agency Dispatch** capability, enabling MCPPT dispatchers assigned to large operational areas to:

- Have up to **2000 contacts** enabled on their WDS address book (vs. current 1000)
- Be assigned those 2000 contacts by CAT Admin via bulk provisioning APIs
- Receive emergency calls/alerts from non-contact agency members whose emergency destination is the dispatcher
- Have non-contact emergency user information automatically populated on the dispatcher's address book upon emergency alert

**Key Changes:**
- Add contact limit resolver that gates 2000-contact capability on `largeAgencyDispatch` feature bit
- Reuse existing provisioning APIs; no new public API contracts
- Batch contact assignment logic remains unchanged (existing 500/request constraint)
- Emergency destination flows remain unchanged

**Backward Compatibility:** Full—subscribers without `largeAgencyDispatch=1` retain existing ~1000 contact limit.

---

## 2. Current State (As-Is)

### 2.1 Contact provisioning architecture

```
┌──────────────┐
│   CAT Admin  │
│     (REST)   │
└──────┬───────┘
       │
       │ POST /modifySubscriberContacts
       │ POST /getSubscSpecificContactList
       ▼
┌─────────────────────────────────────────────┐
│ KnCorpManagementServiceRestWS               │
│   - Receives contact mod/retrieval requests  │
│   - Routes to KnCorpContactMgmtService      │
└──────────────┬────────────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────────┐
│ KnCorpContactMgmtService                    │
│   - Validates (empty, duplicate, etc.)      │
│   - Enforces maxContactsPerSubs limit       │
│   - Calls delegator                         │
└──────────────┬────────────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────────┐
│ KnCorpContactMgmtXDMDelegator              │
│   - Sends to XDM/TTRO backend               │
│   - Handles response/error mapping          │
└──────────────┬────────────────────────────────┘
               │
               ▼
         [XDM/TTRO DB]
```

### 2.2 Current limits (hard-coded or profile)

| Limit | Current | Source | Enforced at |
|-------|---------|--------|-------------|
| Default fetch size | **1000** | `KnCorpServiceConstants.DEFAULT_FETCH_SIZE` | Line 179 |
| Max contacts/subscriber | ~1000 | `maxContactsPerSubs` (profile) | Validation layer |
| Max contacts per request | ~500 | `maxContactsPerRequest` (profile) | Validation layer |
| Emergency feature flag | Exists | `emergConfigTimerFeature` | Profile |

### 2.3 Existing feature flag structure

```java
// KnJsonCorpAdminFS.java (lines 185–190)
@JsonProperty(value = "largeAgencyDispatch")
@Schema(description = "Parameter to define... 1=Enabled / 0=Disabled")
private String largeAgencyDispatch;

// Updated via /updateCorpAdminFS → KnCorpGenericService → delegator
// Feature bit propagated to XDM via KnSubscriberFeatureBitInfo
```

### 2.4 WDS/dispatcher contact retrieval flow

**WCSR (dispatcher device) retrieval path:**
- Endpoint: `POST /getSubsContactList` (line 535)
- Delegator: `KnCorpContactMgmtXDMDelegator.getSubsContactList()` (line 1064)
- Internal flow: `getSpecificContactList(..., CLIENT_TYPE_WCSR, ...)`  (line 1077)
- Response truncation: Applied via `maxContactsLimitFlag` + contact list filtering

---

## 3. Requirements (New)

### 3.1 Functional

**REQ-F1:** CAT Admin shall be able to enable/disable `largeAgencyDispatch` feature for a dispatcher  
- Mechanism: Existing `/updateCorpAdminFS` API (no change)
- Feature bit: `largeAgencyDispatch = 1 (enabled) / 0 (disabled)`
- Persistence: At dispatcher subscriber profile level

**REQ-F2:** CAT Admin shall be able to assign up to 2000 contacts to a large-agency dispatcher  
- Mechanism: Existing `/modifySubscriberContacts` API (no change)
- Batch size: Respects `maxContactsPerRequest` constraint (~500)
- Effective limit: For `largeAgencyDispatch=1` subscribers, allow up to 2000; else ~1000

**REQ-F3:** Dispatcher shall retrieve full 2000-contact list on WDS login/sync  
- Mechanism: Existing `/getSubsContactList` (WCSR path)
- Truncation: No truncation if `largeAgencyDispatch=1` and subscriber has ≤2000 contacts
- Response field: `maxContactsLimitFlag = "-1"` (not truncated)

**REQ-F4:** Emergency non-contact user shall be visible on dispatcher's address book upon alert  
- Mechanism: Existing emergency provisioning + backend emergency interception logic
- Provisioning: `/setSubsEmergencyAttributes` configure non-contact user's emergency destination
- Visibility: TBD (backend/WDS team responsibility to auto-populate on emergency trigger)

### 3.2 Non-functional

**NFR-N1:** Login latency with 2000 contacts ≤ baseline ×1.2 (to be baselined)  
**NFR-N2:** No regression in 1000-contact subscriber performance  
**NFR-N3:** Bulk assignment (4 batches) completes within target SLA (to be defined)  
**NFR-N4:** Emergency destination queries remain <200ms for single-user lookup  

---

## 4. High-Level Design (HLD)

### 4.1 Limit resolution strategy

**New: Effective contact limit resolver**

```
if (subscriber.largeAgencyDispatch == "1") {
    effectiveMaxContacts = 2000;
} else {
    effectiveMaxContacts = maxContactsPerSubs;  // from profile, typically 1000
}

// Apply effective limit in:
//   1. modifySubscriberContacts → validation
//   2. getSubsContactList / getSubscSpecificContactList → truncation logic
```

### 4.2 API contract (no change)

All existing APIs remain unchanged:
- **POST /updateCorpAdminFS** — Enable/disable feature bit (unchanged)
- **POST /modifySubscriberContacts** — Add/remove contacts (validation updated for 2000)
- **POST /getSubsContactList** (WCSR) — Dispatcher retrieves contacts (truncation updated)
- **POST /getSubscSpecificContactList** (CAT) — CAT verifies contacts (truncation updated)
- **POST /setSubsEmergencyAttributes** — Set emergency destination (unchanged)
- **POST /getUserEmergDest** — Query emergency users (unchanged)
- **POST /getSubsEmergencyAttributes** — Get emergency attrs (unchanged)

### 4.3 Component diagram (impacted)

```
┌────────────────────────────────────────────────┐
│ KnCorpManagementServiceRestWS (NO CHANGE)      │
│   - Accept same payloads for all 6 endpoints    │
└──────────────┬─────────────────────────────────┘
               │
    ┌──────────┴──────────┬──────────────────┐
    │                     │                  │
    ▼                     ▼                  ▼
┌──────────────┐ ┌──────────────┐ ┌─────────────────┐
│ KnCorpGeneric│ │KnCorpContact │ │ KnCorpSubsMgmt  │
│  Service     │ │MgmtService   │ │ Service         │
│              │ │              │ │ (Emergency only)│
└──────┬───────┘ └──────┬───────┘ └────────┬────────┘
       │                │                 │
       │ NEW:           │ NEW:             │ NO CHANGE
       │ Effective      │ Effective limit  │
       │ limit lookup   │ enforcement      │
       │                │                 │
       ▼                ▼                 ▼
┌─────────────────────────────────────────────────┐
│ NEW: KnEffectiveContactLimitResolver            │
│   - readFeatureFlag(dispatcher)                  │
│   - readCorpProfile(corp)                        │
│   - resolveEffectiveMax()                        │
└─────────┬───────────────────────────────────────┘
          │
          ▼
     [Delegators + XDM]
```

### 4.4 Feature gate: largeAgencyDispatch bit

**Bit propagation:**
1. CAT Admin calls `/updateCorpAdminFS` with `largeAgencyDispatch=1`
2. `KnCorpGenericService` builds `largeAgencyDispatchList` (line 705)
3. Populates validation input map `LARGE_AGENCY_DISPATCH_LIST` (line 839)
4. Delegator creates `KnSubscriberFeatureBitInfo` (line 761)
5. Sets `setLargeAgencyDispatchFS(1)` (line 761)
6. XDM backend persists feature bit to subscriber profile

**Bit retrieval (on contact op):**
1. `KnEffectiveContactLimitResolver.resolveEffectiveMax(dispatcherMdn, corpId)` calls:
   - Read subscriber feature bits from cache/DB
   - Lookup `largeAgencyDispatch` bit
   - Return effective max (2000 vs. profile default)

### 4.5 Validation point updates

**In `KnCorpContactMgmtService.modifySubscriberContacts()`:**
```java
// Before: validator.validate(inputMap)  // Used hard-coded / profile limit

// After:
int effectiveMax = limitResolver.resolveEffectiveMax(subscriberMdn, corpId);
inputMap.put(EFFECTIVE_MAX_CONTACTS, effectiveMax);
validator.validate(inputMap);  // Now enforces effective max
```

**In contact retrieval delegators:**
```java
// Before: Fetch up to DEFAULT_FETCH_SIZE (1000)
// After:
int effectiveMax = limitResolver.resolveEffectiveMax(subscriberMdn, corpId);
// Fetch/truncate up to effectiveMax (1000 or 2000)
```

### 4.6 Response field behavior (unchanged)

Response field `maxContactsLimitFlag`:
- **"-1"** = OK, contact list is NOT truncated (full list returned)
- **"1"** = Contact list WAS capped at effective limit

Example:
- 1000-contact subscriber with 800 contacts → flag = "-1"
- 2000-contact subscriber with 2000 contacts → flag = "-1"
- 1000-contact subscriber making request with 1200 configured → flag = "1" (truncated to 1000)

---

## 5. Low-Level Design (LLD)

### 5.1 New component: KnEffectiveContactLimitResolver

**File:** `KnEffectiveContactLimitResolver.java` (new)

```java
@Component
public class KnEffectiveContactLimitResolver {
    
    @Autowired
    private KnCorpProfileCache profileCache;
    
    @Autowired
    private KnSubscriberFeatureCache featureCache;
    
    /**
     * Resolve effective contact limit for a subscriber.
     * 
     * Logic:
     *   if (subscriber.largeAgencyDispatch == 1 &&
     *       isLargeAgencyPolicyEligible(corpId)) {
     *       return 2000;
     *   }
     *   return maxContactsPerSubs from profile (typically 1000);
     */
    public int resolveEffectiveMax(String subscriberMdn, String corpId) 
            throws KnException {
        
        // Check feature bit
        boolean largeAgencyEnabled = featureCache
            .getFeatureBit(subscriberMdn, LARGE_AGENCY_DISPATCH_BIT);
        
        if (!largeAgencyEnabled) {
            // Fall back to profile limit
            return profileCache.getMaxContactsPerSubs(corpId);
        }
        
        // Check policy / authorization (future: org-level policy check)
        // if (!isPolicyAllowed(corpId, subscriberMdn)) {
        //     return profileCache.getMaxContactsPerSubs(corpId);
        // }
        
        // Large agency is enabled and authorized
        return 2000;
    }
    
    /**
     * Log for observability
     */
    private void logLimit(String mdn, int effectiveMax, boolean largeAgency) {
        knLogger.info("resolveEffectiveMax", 
            "mdn", KnGDPRTemplate.mdn(mdn), 
            "effectiveMax", effectiveMax,
            "largeAgencyDispatch", largeAgency);
    }
}
```

### 5.2 Validation layer updates

**In `KnCorpContactMgmtService.modifySubscriberContacts()` (lines 646–648):**

```java
// EXISTING CODE (unchanged until line 625)
knLogger.debug(methodName, "Data to be validated is - ", KnGDPRTemplate.encodeInputMap(inputMap));

// NEW: Resolve effective limit
int effectiveMax = limitResolver.resolveEffectiveMax(subscriberMdn, corpId);
inputMap.put(EFFECTIVE_MAX_CONTACTS, effectiveMax);
limitResolver.logLimit(subscriberMdn, effectiveMax, 
    largeAgencyBitIs(subscriberMdn, corpId));

// EXISTING CODE (validation as before)
try {
    knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
    validator.validate(inputMap);  // <- Now uses effectiveMax
    knLogger.info(methodName, "After validating data.Data provided is valid");
    // ...
}
```

### 5.3 Contact retrieval updates

**In `KnCorpContactMgmtXDMDelegator.getSpecificContactList()` (lines 1077+):**

```java
// EXISTING CODE (setup)
xdmRequest.setClientType(clientType);
xdmRequest.setCorpId(corpId);
// ...

// NEW: Resolve effective limit for response truncation
int effectiveMax = limitResolver.resolveEffectiveMax(subscriberMdn, corpId);
customParamMap.put(EFFECTIVE_MAX_CONTACTS, effectiveMax);

// EXISTING: Send to XDM
// ... rest of method unchanged, but delegator will use effectiveMax in response population
```

**In response population (`KnReqResPopulationUtil`):**

```java
// EXISTING (lines 1269, 1300)
// Before:
contact.setMaxContactsLimitFlag("-1");  // Hard-coded

// After:
int effectiveMax = obj.getEffectiveMaxContacts();  // From XDM response
int actualCount = contactList.size();
if (actualCount >= effectiveMax) {
    contact.setMaxContactsLimitFlag("1");  // Truncated
} else {
    contact.setMaxContactsLimitFlag("-1");  // Not truncated
}
```

### 5.4 Constants consolidation

**In `KnCorpServiceConstants.java`:**

```java
// Line 179 (existing)
public static final String DEFAULT_FETCH_SIZE = "1000";

// NEW: Add effective limit keys
public static final String EFFECTIVE_MAX_CONTACTS = "effectiveMaxContacts";
public static final String LARGE_AGENCY_CONTACT_LIMIT = "2000";
public static final int LARGE_AGENCY_CONTACT_LIMIT_INT = 2000;
```

### 5.5 Caching strategy

**Feature bit cache:**
```java
// TTL: 5 minutes (or per-deployment config)
// Key: subscriberMdn
// Populated on first access or pushed on /updateCorpAdminFS
```

**Corp profile cache:**
```java
// TTL: 10 minutes
// Key: corpId
// Provides: maxContactsPerSubs, maxContactsPerRequest, etc.
```

### 5.6 Backward compatibility (critical)

**For existing 1000-contact subscribers:**
1. No feature bit set → `largeAgencyDispatch = 0` (default)
2. `resolveEffectiveMax()` returns profile limit (~1000)
3. Validation + retrieval behave as before
4. Test: Run full regression suite with feature disabled

**For new 2000-contact subscribers:**
1. CAT Admin explicitly sets `largeAgencyDispatch = 1`
2. `resolveEffectiveMax()` returns 2000
3. Validation allows up to 2000 contacts
4. Test: Dedicated 2000-contact test suite

---

## 6. Testing Strategy

### 6.1 Unit tests (new)

**Test class:** `KnEffectiveContactLimitResolverTest`

- `testResolveEffectiveMax_WithFeatureEnabled_Returns2000()`
- `testResolveEffectiveMax_WithFeatureDisabled_ReturnsProfileLimit()`
- `testResolveEffectiveMax_CacheMiss_FetchesFromDB()`

**Test class:** `KnCorpContactMgmtServiceTest` (update existing)

- `testModifySubscriberContacts_1500Contacts_With2000Limit_Success()`
- `testModifySubscriberContacts_2100Contacts_Fails()`
- `testModifySubscriberContacts_Backward_1000LimitPreserved()`

### 6.2 Integration tests

**Test class:** `KnCorpLargeAgencyDispatchIT`

1. **Enable large-agency bit Test**
   - Setup: Dispatcher subscriber in test DB
   - Call: `POST /updateCorpAdminFS` with `largeAgencyDispatch=1`
   - Assert: Feature bit persisted in DB

2. **Assign 2000 contacts Test**
   - Setup: 2000 test contact MDNs
   - Call: 4 × `POST /modifySubscriberContacts` (500 each)
   - Assert: All 2000 contacts stored in DB

3. **Retrieve 2000 contacts Test**
   - Setup: Dispatcher with 2000 contacts + `largeAgencyDispatch=1`
   - Call: `POST /getSubsContactList` (client type = WCSR)
   - Assert: Response contains all 2000, `maxContactsLimitFlag="-1"`

4. **Backward compat Test**
   - Setup: Dispatcher with `largeAgencyDispatch=0`, 900 contacts
   - Call: `POST /getSubscSpecificContactList`
   - Assert: Response contains all 900, profile limit still ~1000

5. **Batch size limit Test**
   - Setup: Dispatcher subscriber
   - Call: `POST /modifySubscriberContacts` with 1000 contacts in single request
   - Assert: Request fails (exceeds `maxContactsPerRequest`)

### 6.3 Performance tests

**Test:** `largency-dispatcher-perf.jmx` (JMeter)

- Ramp up: 50 dispatchers over 60s
- Operations:
  - 30% `getSubsContactList` with 2000 contacts
  - 20% `modifySubscriberContacts` (bulk assign)
  - 50% emergency provision ops
- Duration: 10 minutes
- SLA targets:
  - Mean latency ≤ 500ms (contact retrieve)
  - p95 latency ≤ 1000ms
  - Error rate ≤ 0.5%

### 6.4 Emergency path validation

**Test:** `setEmergencyDestAndVerify()`

1. Create non-contact emergency user
2. Set emergency destination = dispatcher
3. Query emergency destination list
4. Assert user appears in results

---

## 7. Deployment & Rollout Plan

### 7.1 Phases

| Phase | Duration | Scope | Acceptance Criteria |
|-------|----------|-------|-------------------- |
| **A: Feature Complete** | 1 sprint | Dev/feature branch | Code review passed, unit tests ≥80% coverage |
| **B: Integration Testing** | 1 sprint | QA env (10–20 dispatchers) | All integration tests pass, perf baseline ✓ |
| **C: Pilot (Beta)** | 2 weeks | 1–2 prod regions, opt-in | Real traffic validated, < 1% error rate |
| **D: General Availability** | 1–2 weeks | Gradual rollout (25%→50%→100%) | All metrics within SLA, rollback plan ready |

### 7.2 Rollback criteria

- Error rate (5xx) > 2% for duration ≥ 5min
- Mean latency (contact retrieve) > 1000ms
- Feature bit propagation failure > 5%

**Rollback:** Disable resolver (revert to profile limit), reset feature bits to 0.

### 7.3 Deployment checklist

- [ ] DB migration for cache/config (if needed)
- [ ] Feature flag in ops console (to disable resolver)
- [ ] Alerting configured (effective max > 2000 attempts, etc.)
- [ ] Runbook created for ops team
- [ ] Stakeholder sign-off on design + test plan

---

## 8. Risk Analysis

| Risk | Impact | Likelihood | Mitigation |
|------|--------|-----------|-----------|
| Feature bit not propagated to WDS client | HIGH | LOW | Test feature flag flow end-to-end; cache consistency checks |
| Contact truncation logic broken | HIGH | MEDIUM | Full regression suite; shadow traffic before rollout |
| Timeout on 2000-contact retrieval | MEDIUM | MEDIUM | Performance baseline testing; add async pagination option (future) |
| Emergency non-contact popul. delayed | MEDIUM | MEDIUM | Coordinate with backend team; test end-to-end flow |
| DB/cache lookup on every request (perf) | MEDIUM | MEDIUM | Implement aggressive caching (5–10min TTL); monitor cache hit rate |
| Backward compatibility failure | HIGH | LOW | Dedicated regression suite; feature flag per subscriber |

---

## 9. Stakeholder Decisions Required

### Decision 1: Effective limit = 2000 hard-coded or configurable?

**Options:**
- A) Hard-code to 2000 (current design)
- B) Make configurable per corp/system

**Recommendation:** A (hard-coded) — simpler, less error-prone. Future: Move to configurable if policy changes.

**Owner:** Product Owner | **Due:** Before Phase B

---

### Decision 2: Emergency non-contact visibility — who owns?

**Current:** Unknown (backend/WDS team scope, outside provisioning)

**Need:** Confirm responsibility boundary.

**Proposal:** Provisioning team:
- Ensures emergency destination is set + queryable
- Provides emergency user list API result  

Backend/WDS team:
- Intercepts emergency trigger event
- Queries emergency user list
- Populates address book dynamically

**Owner:** MCPPT Domain Owner | **Due:** Before Phase C

---

### Decision 3: Cache TTL for feature bit?

**Options:**
- 1 minute (tight, but cache miss issues)
- 5 minutes (balanced)
- 10 minutes (less DB load, drift risk)

**Recommendation:** 5 minutes (prod-tested; refresh on /updateCorpAdminFS)

**Owner:** Provisioning Team Lead | **Due:** Code review

---

## 10. Success Metrics

| Metric | Target | Definition |
|--------|--------|-----------|
| **Feature adoption** | >80% eligible dispatchers enable within 3mo | Count of `largeAgencyDispatch=1` bits |
| **Contact retrieval latency** | ≤500ms p95 | Time from request to response for 2000-contact dispatcher |
| **Error rate** | <0.5% | 5xx errors / total modifySubscriberContacts + get* calls |
| **Regression** | 0 regressions | Test pass rate 1000-contact path ≥99% |
| **Emergency visibility** | 100% + | Count of non-contact emergency users queryable in <200ms |

---

## 11. Timeline & Ownership

| Artifact | Owner | Due | Status |
|----------|-------|-----|--------|
| Design review & decision 1–3 | All stakeholders | **TBD** | 🔴 Pending |
| LLD code + unit tests | Eng Lead | Sprint +1 | 🟡 Planned |
| Integration tests | QA Lead | Sprint +1 | 🟡 Planned |
| Perf testing | Perf Team | Sprint +2 | 🟡 Planned |
| Deployment runbook | SRE | Sprint +2 | 🟡 Planned |
| Phase A (feature complete) | Eng Lead | Sprint +1 | 🟡 Planned |
| Phase B (QA/integration) | QA Lead | Sprint +2 | 🟡 Planned |
| Phase C (pilot) | Deployment Lead | Week +8 | 🟡 Planned |
| Phase D (GA) | Deployment Lead | Week +10 | 🟡 Planned |

---

## 12. Appendix: API Reference

### A. Curl command reference

See [`PDMBB-8898-large-agency-test.sh`](#test-script) for full bash examples.

**Quick reference:**

```bash
# Enable large agency
curl -X POST http://localhost:8080/RestPoCCorp/updateCorpAdminFS \
  -H "Authorization: Bearer ..." \
  -H "Content-Type: application/json" \
  -d '{
    "corpId": "12345",
    "subscrInfoList": {
      "subsFeatureInfo": [{
        "subscriberMdn": "15551000001",
        "cAdminFS": { "largeAgencyDispatch": "1" }
      }]
    },
    "authInfo": {...}, "transactionInfo": {...}
  }'

# Assign 500 contacts (repeat 4x for 2000 total)
curl -X POST http://localhost:8080/RestPoCCorp/modifySubscriberContacts \
  -H "Authorization: Bearer ..." \
  -H "Content-Type: application/json" \
  -d '{
    "corpId": "12345",
    "subscriberMdn": "15551000001",
    "addedMdnList": { "value": ["1555000001", ...500 total...] },
    "authInfo": {...}, "transactionInfo": {...}
  }'

# Get dispatcher address book (WDS)
curl -X POST http://localhost:8080/RestPoCCorp/getSubsContactList \
  -H "Authorization: Bearer ..." \
  -H "Content-Type: application/json" \
  -d '{
    "corpId": "12345",
    "subscriberMdn": "15551000001",
    "authInfo": {
      "clientInfo": { "clientType": "11" },  # 11 = WCSR/WDS
      ...
    },
    "transactionInfo": {...}
  }' | jq '.totalContacts, .maxContactsLimitFlag'
```

### B. Database schema (no changes assumed)

Existing tables unchanged:
- `DG.XDMS_SVC_CONFIG` — Corp-level config (maxCorpContactsPerSubscr, etc.)
- Subscriber feature bits — Already support `largeAgencyDispatch`

Future (if needed):
- Add effective limit cache table for high-frequency lookups

---

## 13. Sign-off

| Role | Name | Date | Notes |
|------|------|------|-------|
| **Provisioning Lead** | TBD | --- | Design approved? |
| **CAT/WDS Integration Lead** | TBD | --- | API contracts OK? |
| **MCPPT Domain Owner** | TBD | --- | Emergency path ownership clear? |
| **QA Lead** | TBD | --- | Test plan sufficient? |
| **SRE/Deployment Lead** | TBD | --- | Rollout plan realistic? |
| **Product Owner** | TBD | --- | Scope & timeline agreed? |

---

**Document Version:** 1.0  
**Last Updated:** July 16, 2026  
**Next Review:** After stakeholder sign-off (see above)  

