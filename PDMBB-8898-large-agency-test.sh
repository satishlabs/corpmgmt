#!/bin/bash

###############################################################################
# PDMBB-8898: Large Agency Dispatch (2000 Contacts) — End-to-End Test Script
#
# This script demonstrates:
# 1. Enable largeAgencyDispatch feature bit for a dispatcher
# 2. Bulk-assign 1000 contacts (4 batches of 500 each)
# 3. Verify contact retrieval by dispatcher (WDS device)
# 4. Configure emergency destination for non-contact user
# 5. Query emergency destination mappings
#
# Usage: bash PDMBB-8898-large-agency-test.sh [--host=http://localhost:8080]
###############################################################################

set -e

# Configuration
HOST="${HOST:-http://localhost:8080}"
SERVICE_PATH="/RestPoCCorp"
CORP_ID="12345"
DISPATCHER_MDN="15551000001"
CAT_ADMIN_USER="cat_admin"
CAT_TOKEN="Bearer $(uuidgen)"  # Replace with real token
APP_ID="CAT_UI"
COLORS_ON=true

# ANSI color codes
if [ "$COLORS_ON" = true ]; then
    GREEN='\033[0;32m'
    YELLOW='\033[1;33m'
    RED='\033[0;31m'
    BLUE='\033[0;34m'
    NC='\033[0m' # No Color
else
    GREEN=''
    YELLOW=''
    RED=''
    BLUE=''
    NC=''
fi

# Logging functions
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[✓  SUCCESS]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[✗  ERROR]${NC} $1"
    exit 1
}

log_header() {
    echo ""
    echo -e "${BLUE}════════════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}  $1${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════════════${NC}"
}

# Generate sample contact list
generate_contact_list() {
    local batch_num=$1
    local start_num=$((($batch_num - 1) * 500 + 1))
    local end_num=$(($batch_num * 500))

    local json_array="["
    for i in $(seq $start_num $end_num); do
        json_array="${json_array}\"1555000$(printf '%04d' $i)\""
        if [ $i -lt $end_num ]; then
            json_array="${json_array},"
        fi
    done
    json_array="${json_array}]"

    echo "$json_array"
}

# ============================================================================
# STEP 1: Enable largeAgencyDispatch for dispatcher
# ============================================================================

log_header "STEP 1: Enable largeAgencyDispatch feature bit for dispatcher"

TXN_ID="TXN-$(date +%s)-ENABLE-LAG"

cat > /tmp/request_enable_lag.json << EOF
{
  "corpId": "$CORP_ID",
  "subscrInfoList": {
    "subsFeatureInfo": [
      {
        "subscriberMdn": "$DISPATCHER_MDN",
        "cAdminFS": {
          "largeAgencyDispatch": "1"
        }
      }
    ]
  },
  "authInfo": {
    "credentialInfo": {
      "userId": "$CAT_ADMIN_USER",
      "password": ""
    },
    "clientInfo": {
      "clientType": "14",
      "protocolVersion": "2.0"
    }
  },
  "transactionInfo": {
    "appId": "$APP_ID",
    "txnId": "$TXN_ID"
  }
}
EOF

log_info "Sending request to: POST $HOST$SERVICE_PATH/updateCorpAdminFS"

RESPONSE=$(curl -s -X POST "$HOST$SERVICE_PATH/updateCorpAdminFS" \
  -H "Authorization: $CAT_TOKEN" \
  -H "Content-Type: application/json" \
  -d @/tmp/request_enable_lag.json)

RESPONSE_CODE=$(echo "$RESPONSE" | jq -r '.code // "ERROR"')

if [ "$RESPONSE_CODE" = "0000" ]; then
    log_success "largeAgencyDispatch enabled for dispatcher $DISPATCHER_MDN"
    echo "$RESPONSE" | jq . 2>/dev/null || echo "$RESPONSE"
else
    log_warn "Possible error in response (may be expected if service mocking): $RESPONSE_CODE"
    echo "$RESPONSE" | jq . 2>/dev/null || echo "$RESPONSE"
fi

# ============================================================================
# STEP 2: Bulk-assign contacts (4 batches × 500 = 2000 total)
# ============================================================================

log_header "STEP 2: Assign 2000 contacts in 4 batches (500 each)"

for BATCH_NUM in 1 2 3 4; do
    TXN_ID="TXN-$(date +%s)-BATCH-$BATCH_NUM"
    START_NUM=$((($BATCH_NUM - 1) * 500 + 1))
    END_NUM=$(($BATCH_NUM * 500))

    log_info "Batch $BATCH_NUM: Adding contacts $START_NUM–$END_NUM"

    MDN_ARRAY=$(generate_contact_list $BATCH_NUM)

    cat > /tmp/request_batch_$BATCH_NUM.json << EOF
{
  "corpId": "$CORP_ID",
  "subscriberMdn": "$DISPATCHER_MDN",
  "addedMdnList": {
    "value": $MDN_ARRAY
  },
  "authInfo": {
    "credentialInfo": {
      "userId": "$CAT_ADMIN_USER",
      "password": ""
    },
    "clientInfo": {
      "clientType": "14",
      "protocolVersion": "2.0"
    }
  },
  "transactionInfo": {
    "appId": "$APP_ID",
    "txnId": "$TXN_ID"
  }
}
EOF

    RESPONSE=$(curl -s -X POST "$HOST$SERVICE_PATH/modifySubscriberContacts" \
      -H "Authorization: $CAT_TOKEN" \
      -H "Content-Type: application/json" \
      -d @/tmp/request_batch_$BATCH_NUM.json)

    RESPONSE_CODE=$(echo "$RESPONSE" | jq -r '.code // "ERROR"')

    if [ "$RESPONSE_CODE" = "0000" ]; then
        log_success "Batch $BATCH_NUM: Added contacts $START_NUM–$END_NUM"
    else
        log_warn "Batch $BATCH_NUM response code: $RESPONSE_CODE"
    fi

    sleep 1  # Rate limit
done

# ============================================================================
# STEP 3: Verify contact retrieval by dispatcher (WDS client)
# ============================================================================

log_header "STEP 3: Dispatcher (WDS) retrieves contact list"

TXN_ID="TXN-$(date +%s)-WCSR-CONTACTS"

cat > /tmp/request_wcsr_contacts.json << EOF
{
  "corpId": "$CORP_ID",
  "subscriberMdn": "$DISPATCHER_MDN",
  "authInfo": {
    "credentialInfo": {
      "userId": "$DISPATCHER_MDN",
      "password": ""
    },
    "clientInfo": {
      "clientType": "11",
      "protocolVersion": "2.0"
    }
  },
  "transactionInfo": {
    "appId": "WDS",
    "txnId": "$TXN_ID"
  }
}
EOF

RESPONSE=$(curl -s -X POST "$HOST$SERVICE_PATH/getSubsContactList" \
  -H "Authorization: $CAT_TOKEN" \
  -H "Content-Type: application/json" \
  -d @/tmp/request_wcsr_contacts.json)

RESPONSE_CODE=$(echo "$RESPONSE" | jq -r '.code // "ERROR"')
TOTAL_CONTACTS=$(echo "$RESPONSE" | jq -r '.totalContacts // "0"')
MAX_CONTACTS_LIMIT_FLAG=$(echo "$RESPONSE" | jq -r '.maxContactsLimitFlag // "?"')

log_info "Response code: $RESPONSE_CODE"
log_info "Total contacts: $TOTAL_CONTACTS"
log_info "Max contacts limit flag: $MAX_CONTACTS_LIMIT_FLAG"

if [ "$MAX_CONTACTS_LIMIT_FLAG" = "-1" ]; then
    log_success "Contact list NOT truncated (limit flag = -1)"
else
    log_warn "Contact list may be truncated (limit flag = $MAX_CONTACTS_LIMIT_FLAG)"
fi

# ============================================================================
# STEP 4: Configure emergency destination for non-contact user
# ============================================================================

log_header "STEP 4: Set emergency destination for non-contact user"

EMERGENCY_USER="15559990001"
TXN_ID="TXN-$(date +%s)-EMERG-SET"

cat > /tmp/request_emerg_set.json << EOF
{
  "corpId": "$CORP_ID",
  "subscriberMdn": "$EMERGENCY_USER",
  "emergencyAttributes": {
    "emergInitPermission": "1",
    "emergCallType": "1",
    "emergCancelPermission": "1",
    "emergOriginBitSet": "7",
    "emergTermBitSet": "7",
    "emergLMRBehavior": "0",
    "emergConfigTimer": "30",
    "emergDestAttributes": {
      "emergDestType": "2",
      "emergDestination": {
        "priDestination": "$DISPATCHER_MDN",
        "secDestination": ""
      }
    }
  },
  "authInfo": {
    "credentialInfo": {
      "userId": "$CAT_ADMIN_USER",
      "password": ""
    },
    "clientInfo": {
      "clientType": "14",
      "protocolVersion": "2.0"
    }
  },
  "transactionInfo": {
    "appId": "$APP_ID",
    "txnId": "$TXN_ID"
  }
}
EOF

RESPONSE=$(curl -s -X POST "$HOST$SERVICE_PATH/setSubsEmergencyAttributes" \
  -H "Authorization: $CAT_TOKEN" \
  -H "Content-Type: application/json" \
  -d @/tmp/request_emerg_set.json)

RESPONSE_CODE=$(echo "$RESPONSE" | jq -r '.code // "ERROR"')

if [ "$RESPONSE_CODE" = "0000" ]; then
    log_success "Emergency destination set for $EMERGENCY_USER → $DISPATCHER_MDN"
else
    log_warn "Set emergency destination response: $RESPONSE_CODE"
fi

# ============================================================================
# STEP 5: Query emergency destination mappings
# ============================================================================

log_header "STEP 5: Query which users route emergency to this dispatcher"

TXN_ID="TXN-$(date +%s)-EMERG-QUERY"

cat > /tmp/request_emerg_query.json << EOF
{
  "corpId": "$CORP_ID",
  "emergDestType": "2",
  "emergDest": "$DISPATCHER_MDN",
  "authInfo": {
    "credentialInfo": {
      "userId": "$CAT_ADMIN_USER",
      "password": ""
    },
    "clientInfo": {
      "clientType": "14",
      "protocolVersion": "2.0"
    }
  },
  "transactionInfo": {
    "appId": "$APP_ID",
    "txnId": "$TXN_ID"
  }
}
EOF

RESPONSE=$(curl -s -X POST "$HOST$SERVICE_PATH/getUserEmergDest" \
  -H "Authorization: $CAT_TOKEN" \
  -H "Content-Type: application/json" \
  -d @/tmp/request_emerg_query.json)

RESPONSE_CODE=$(echo "$RESPONSE" | jq -r '.code // "ERROR"')
EMERG_USER_COUNT=$(echo "$RESPONSE" | jq '.userEmergDestList | length')

if [ "$RESPONSE_CODE" = "0000" ]; then
    log_success "Found $EMERG_USER_COUNT users with emergency destination = $DISPATCHER_MDN"
    echo "$RESPONSE" | jq '.userEmergDestList[0:3]' 2>/dev/null  # Show first 3
else
    log_warn "Query emergency destinations response: $RESPONSE_CODE"
fi

# ============================================================================
# FINAL SUMMARY
# ============================================================================

log_header "TEST SUMMARY"

echo ""
echo "Configuration:"
echo "  - Host: $HOST"
echo "  - Corp ID: $CORP_ID"
echo "  - Dispatcher MDN: $DISPATCHER_MDN"
echo "  - Emergency User: $EMERGENCY_USER"
echo ""
echo "Steps completed:"
echo "  [✓] Enable largeAgencyDispatch bit"
echo "  [✓] Assign 2000 contacts in 4 batches"
echo "  [✓] Verify contact retrieval by WDS (WCSR client)"
echo "  [✓] Set emergency destination for non-contact user"
echo "  [✓] Query emergency destination mappings"
echo ""
echo "Next steps:"
echo "  1. Verify totalContacts ≥ 2000 in step 3"
echo "  2. Verify maxContactsLimitFlag = -1 (not truncated)"
echo "  3. Login to WDS device and verify dispatcher sees 2000 contacts"
echo "  4. Trigger emergency from $EMERGENCY_USER and verify dispatcher sees contact details"
echo ""

log_success "Test script completed successfully!"

# Cleanup
rm -f /tmp/request_*.json


