# Existing 1000 Contact Flow Map

## Purpose
This note maps the **current APIs and code paths** that enforce the existing ~1000 contact behavior, including dispatcher and WDS interaction.

---

## 1) APIs currently used for contact assignment/retrieval

### A. Enable/Disable Large Agency bit (dispatcher feature gate)
- **API:** `POST /RestPoCCorp/updateCorpAdminFS`
- **Controller:** `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/api/KnCorpManagementServiceRestWS.java` (around line 755)
- **Feature field:** `largeAgencyDispatch` in `KnJsonCorpAdminFS`
- **Relevant files:**
  - `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/jsonbeans/KnJsonCorpAdminFS.java`
  - `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/services/impl/KnCorpGenericService.java`
  - `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/delegator/KnCorpCommonXDMDelegator.java`

### B. Assign contacts to dispatcher
- **API:** `POST /RestPoCCorp/modifySubscriberContacts`
- **Controller:** `KnCorpManagementServiceRestWS.java` (around line 343)
- **Service validation + enforcement:**
  - `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/services/impl/KnCorpContactMgmtService.java`
  - Validation call at `validator.validate(inputMap)` (around line 648)
- **Delegator call:** `contactMgmtDelegator.modifySubscriberContacts(...)` (around line 670)

### C. Dispatcher/CAT contact retrieval (truncated-by-limit behavior)
- **Dispatcher/WDS path:** `POST /RestPoCCorp/getSubsContactList`
  - `KnCorpManagementServiceRestWS.java` (around line 535)
  - Delegator path: `KnCorpContactMgmtXDMDelegator.getSubsContactList(...)` (around line 1064)
- **CAT path:** `POST /RestPoCCorp/getSubscSpecificContactList`
  - `KnCorpManagementServiceRestWS.java` (around line 502)
  - Delegator path: `KnCorpContactMgmtXDMDelegator.getSubscSpecificContactList(...)` (around line 1072)
- **Swagger text indicates filtered/truncated list based on max contacts** near line 505 in `KnCorpManagementServiceRestWS.java`.

---

## 2) Where the "1000" comes from

### Hard-coded defaults
- `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/util/KnCorpServiceConstants.java`
  - `DEFAULT_FETCH_SIZE = "1000"` (around line 179)
  - `FETCH_SIZE1000 = "fetchSize1000"` (around line 1564)

### Profile-driven max
- `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/jsonbeans/KnJsonCorpProfileInfo.java`
  - `maxContactsPerSubs` (lines ~72-75)
  - `maxContactsPerRequest` (lines ~98-101)

### DB load of service config (TTRO)
- `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/ttro/dao/KnTTROPrimaryConfigDAO.java`
  - Reads `MaxCorpContactsPerSubscr` into `setMaxCorpContactsPerSubs(...)`
  - Reads `MAXCONTACTSPERREQUEST` into `setMaxContactPerRequest(...)`

---

## 3) Dispatcher and WDS interaction path

1. Dispatcher client (WDS/WCSR) calls `POST /getSubsContactList`
2. Controller forwards to contact service
3. Service delegates to `KnCorpContactMgmtXDMDelegator.getSubsContactList(...)`
4. Delegator calls `getSpecificContactList(..., CLIENT_TYPE_WCSR, ...)`
5. Backend returns contacts constrained by configured limit
6. Response population sets contact fields including `maxContactsLimitFlag`

Related response population file:
- `src/main/java/com/kodiak/inboundservices/soap/corpmgmt/util/KnReqResPopulationUtil.java`

---

## 4) Emergency APIs used with dispatcher destination

### Configure emergency destination (including non-contact user)
- **API:** `POST /RestPoCCorp/setSubsEmergencyAttributes`
- **Controller:** `KnCorpManagementServiceRestWS.java` (around line 1968)
- **Service:** `KnCorpSubsMgmtService.setEmergencyAttributes(...)`

### Query users mapped to dispatcher emergency destination
- **API:** `POST /RestPoCCorp/getUserEmergDest`
- **Controller:** `KnCorpManagementServiceRestWS.java` (around line 2124)
- **Service:** `KnCorpSubsMgmtService.getUserEmergDest(...)` (TTRO/XDM route)

### Retrieve emergency attrs for one subscriber
- **API:** `POST /RestPoCCorp/getSubsEmergencyAttributes`
- **Controller:** `KnCorpManagementServiceRestWS.java` (around line 1999)

---

## 5) Quick cURL templates

```bash
curl -X POST "http://<host>:8080/RestPoCCorp/updateCorpAdminFS" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"corpId":"12345","subscrInfoList":{"subsFeatureInfo":[{"subscriberMdn":"15551000001","cAdminFS":{"largeAgencyDispatch":"1"}}]},"authInfo":{},"transactionInfo":{}}'
```

```bash
curl -X POST "http://<host>:8080/RestPoCCorp/modifySubscriberContacts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"corpId":"12345","subscriberMdn":"15551000001","addedMdnList":{"value":["15550000001"]},"authInfo":{},"transactionInfo":{}}'
```

```bash
curl -X POST "http://<host>:8080/RestPoCCorp/getSubsContactList" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"corpId":"12345","subscriberMdn":"15551000001","authInfo":{},"transactionInfo":{}}'
```

```bash
curl -X POST "http://<host>:8080/RestPoCCorp/setSubsEmergencyAttributes" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"corpId":"12345","subscriberMdn":"15559990001","emergencyAttributes":{"emergInitPermission":"1","emergDestAttributes":{"emergDestType":"2","emergDestination":{"priDestination":"15551000001"}}},"authInfo":{},"transactionInfo":{}}'
```

```bash
curl -X POST "http://<host>:8080/RestPoCCorp/getUserEmergDest" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"corpId":"12345","emergDestType":"2","emergDest":"15551000001","authInfo":{},"transactionInfo":{}}'
```

---

## 6) Practical summary
- Existing behavior is a combination of:
  - hard-coded fetch defaults (`1000`),
  - corp/profile limits (`maxContactsPerSubs`), and
  - validator enforcement in contact management service.
- Dispatcher-to-WDS list retrieval path is through `getSubsContactList` and WCSR client-type delegator flow.
- Emergency mapping APIs already exist for non-contact users routed to dispatcher.

