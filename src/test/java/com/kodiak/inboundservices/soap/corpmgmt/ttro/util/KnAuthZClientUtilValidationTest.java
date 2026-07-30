package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonAdminDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnAuthZClientUtil;
import com.kodiak.service.AuthzAgencyPermissionLevelInterface;
import com.kodiak.service.AuthzResourceInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link KnAuthZClientUtil#validateAdminDetailsForCreateHierarchy}.
 *
 * Rules verified:
 *  - Parent userId must NOT appear in any descendant (except "Department Admin" role).
 *  - Same-level siblings MAY share a userId.
 *  - Top-level orgs are independent (Bug 1 guard).
 *  - Child-to-grandchild conflicts are caught (Bug 2 guard).
 */
@ExtendWith(MockitoExtension.class)
class KnAuthZClientUtilValidationTest {

    @Mock private AuthzAgencyPermissionLevelInterface authzAgencyPermissionLevelInterface;
    @Mock private AuthzResourceInterface              authzResourceInterface;

    @InjectMocks
    private KnAuthZClientUtil util;

    // ── Builders ────────────────────────────────────────────────────────────

    private KnJsonAdminDTO admin(String userId, String role) {
        KnJsonAdminDTO dto = mock(KnJsonAdminDTO.class);
        lenient().when(dto.getUserId()).thenReturn(userId);
        lenient().when(dto.getRole()).thenReturn(role);
        return dto;
    }

    /** Terminal node — no children. */
    private KnJsonIdDetailsRequest leaf(String name, KnJsonAdminDTO... admins) {
        KnJsonIdDetailsRequest req = mock(KnJsonIdDetailsRequest.class);
        lenient().when(req.getIdName()).thenReturn(name);
        lenient().when(req.getAdmins()).thenReturn(admins.length > 0 ? Arrays.asList(admins) : null);
        lenient().when(req.getIdDetailsList()).thenReturn(null);
        return req;
    }

    /** Node with children. Replace KnJsonIdDetailsList if the actual class name differs. */
    private KnJsonIdDetailsRequest node(String name, List<KnJsonAdminDTO> admins, KnJsonIdDetailsRequest... children) {
        KnJsonIdDetailsRequest req         = mock(KnJsonIdDetailsRequest.class);
        KnJsonIdDetailsListRequest wrapper = mock(KnJsonIdDetailsListRequest.class);
        lenient().when(req.getIdName()).thenReturn(name);
        lenient().when(req.getAdmins()).thenReturn(admins);
        lenient().when(wrapper.getIdDetails()).thenReturn(children);   // ← array, not List
        lenient().when(req.getIdDetailsList()).thenReturn(wrapper);
        return req;
    }



    // ── Null / empty input ──────────────────────────────────────────────────

    @Test
    void nullInput_returnsNull() {
        assertNull(util.validateAdminDetailsForCreateHierarchy(null));
    }

    @Test
    void emptyArray_returnsNull() {
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[0]));
    }

    @Test
    void noAdminsAnywhere_returnsNull() {
        KnJsonIdDetailsRequest child  = leaf("Child");
        KnJsonIdDetailsRequest parent = node("Parent", null, child);
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent}));
    }

    // ── Happy path — no conflict ────────────────────────────────────────────

    @Test
    void differentUserIdsInParentAndChild_returnsNull() {
        KnJsonIdDetailsRequest child  = leaf("Child", admin("user2", "Org Admin"));
        KnJsonIdDetailsRequest parent = node("Parent", List.of(admin("user1", "Org Admin")), child);
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent}));
    }

    @Test
    void siblingsCanShareSameUserId_returnsNull() {
        // Same userId at the same level is allowed
        KnJsonIdDetailsRequest sibA   = leaf("SibA", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest sibB   = leaf("SibB", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest parent = node("Parent", null, sibA, sibB);
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent}));
    }

    @Test
    void topLevelOrgsAreIndependent_returnsNull() {
        // Bug 1 guard: OrgA admins must NOT bleed into OrgB's ancestor map
        KnJsonIdDetailsRequest orgA     = leaf("OrgA", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest orgBChild = leaf("OrgBChild", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest orgB     = node("OrgB", null, orgBChild);

        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{orgA, orgB}));
    }

    @Test
    void deepHierarchyAllDifferentUserIds_returnsNull() {
        KnJsonIdDetailsRequest lvl4 = leaf("L4", admin("user4", "Org Admin"));
        KnJsonIdDetailsRequest lvl3 = node("L3", List.of(admin("user3", "Org Admin")), lvl4);
        KnJsonIdDetailsRequest lvl2 = node("L2", List.of(admin("user2", "Org Admin")), lvl3);
        KnJsonIdDetailsRequest lvl1 = node("L1", List.of(admin("user1", "Org Admin")), lvl2);
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{lvl1}));
    }

    // ── Department Admin exemption ──────────────────────────────────────────

    @Test
    void childAdminHasDepartmentAdminRole_exempt_returnsNull() {
        // "Department Admin" in the CHILD is skipped during conflict check
        KnJsonIdDetailsRequest child  = leaf("Child", admin("user1", "Department Admin"));
        KnJsonIdDetailsRequest parent = node("Parent", List.of(admin("user1", "Org Admin")), child);
        assertNull(util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent}));
    }

    @Test
    void parentHasDeptAdminRole_childSameUserNonDeptAdmin_returnsConflict() {
        // Parent admins are added to ancestor map WITHOUT role filtering.
        // Child's user1 as "Org Admin" (not exempt) → conflict.
        KnJsonIdDetailsRequest child  = leaf("Child", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest parent = node("Parent", List.of(admin("user1", "Department Admin")), child);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent});
        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user1"));
    }

    // ── Conflict scenarios ──────────────────────────────────────────────────

    @Test
    void parentChildSameUserId_returnsConflictWithFullDetails() {
        KnJsonIdDetailsRequest child  = leaf("ChildOrg", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest parent = node("ParentOrg", List.of(admin("user1", "Org Admin")), child);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent});

        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user1"));
        assertTrue(result.getMessage().contains("ChildOrg"));
        assertTrue(result.getMessage().contains("ParentOrg"));
        assertEquals("user1",    result.getAdditionalInfo().get("conflictingUserId"));
        assertEquals("ChildOrg", result.getAdditionalInfo().get("conflictingHierarchy"));
    }

    @Test
    void childGrandchildSameUserId_returnsConflict() {
        // Bug 2 guard: child's admins must be present in grandchild's ancestor map.
        // user2 in child AND grandchild → conflict (only works after Bug 2 fix).
        KnJsonIdDetailsRequest grandChild = leaf("GrandChild", admin("user2", "Org Admin"));
        KnJsonIdDetailsRequest child      = node("Child", List.of(admin("user2", "Org Admin")), grandChild);
        KnJsonIdDetailsRequest parent     = node("Parent", List.of(admin("user1", "Org Admin")), child);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent});

        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user2"));
        assertTrue(result.getMessage().contains("GrandChild"));
    }

    @Test
    void parentGrandchildSameUserId_intermediateChildHasDifferentUser_returnsConflict() {
        // user1 skips one level but must still be caught at grandchild
        KnJsonIdDetailsRequest grandChild = leaf("GrandChild", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest child      = node("Child", List.of(admin("user2", "Org Admin")), grandChild);
        KnJsonIdDetailsRequest parent     = node("Parent", List.of(admin("user1", "Org Admin")), child);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent});

        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user1"));
        assertTrue(result.getMessage().contains("GrandChild"));
    }

    @Test
    void multipleAdminsOneConflicts_returnsConflict() {
        // Parent: [user1, user2]; Child: [user2, user3] → user2 conflicts
        KnJsonIdDetailsRequest child  = leaf("Child",  admin("user2", "Org Admin"), admin("user3", "Org Admin"));
        KnJsonIdDetailsRequest parent = node("Parent", List.of(admin("user1", "Org Admin"), admin("user2", "Org Admin")), child);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{parent});

        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user2"));
    }

    @Test
    void conflictInSecondTopLevelOrg_returnsConflict() {
        // First top-level org is clean; second has a parent-child conflict
        KnJsonIdDetailsRequest orgA     = leaf("OrgA", admin("user1", "Org Admin"));
        KnJsonIdDetailsRequest orgBChild = leaf("OrgBChild", admin("user2", "Org Admin"));
        KnJsonIdDetailsRequest orgB     = node("OrgB", List.of(admin("user2", "Org Admin")), orgBChild);

        KnStatusInfo result = util.validateAdminDetailsForCreateHierarchy(new KnJsonIdDetailsRequest[]{orgA, orgB});

        assertNotNull(result);
        assertEquals("27418", result.getCode());
        assertTrue(result.getMessage().contains("user2"));
        assertTrue(result.getMessage().contains("OrgBChild"));
        assertTrue(result.getMessage().contains("OrgB"));
    }
}