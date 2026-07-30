/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.resources.KnGDPRTemplate;

import java.sql.Timestamp;
import java.util.Map;

public class KnCorpSubscriberDTO implements Comparable<KnCorpSubscriberDTO> , Cloneable {

    private int corpId;
    private String mdn;
    private String name;
    private String oldName;
    private int subscriptionType;
    private int serviceAuthStatus;
    private boolean externalContact;

    private int maxContactLimitFlag;
    private int groupETag;
    private long etag;
    private int contactCount;
    private int clientType;
    private int parentId;

    private String activationCode;
    private Timestamp activationTimestamp;
    private Timestamp expiryTime;
    //Notification Capability bit
    private boolean notfnCapabiliy;

    //stores the PoC Home
    private String pocHome;
    //stores the presence Home
    private String presenceHome;

    private String xdmsHome;

    private String subscEmail;
    private int pamAccId;
    private String subsActiveFS1;
    private String subsActiveFS2;
    private String corpAdminFS1;
    private String corpAdminFS2;

    private long lastProfileUpdateTime;
    private int clientPVmajorVer;
    private int clientPVminorVer;
    private Integer dispatchGrpmember;
    // POCHOME,PRESENCEHOME,XDMSHOME,CLIENTFS1,SUBSCRIBERFS1, OPSFS1

    private String clientFs2;
    private String subscriberFs2;
    private String opsFs2;

    private int subsType;
    //This variable tells about the external contact type.
    private int contact_type;

    private Map<String, Object> customMap;

    //Modified for 8.1.1 changes
    private int callInitiatePermission;
    private int callReceivePermission;
    private int inCallPermission;
    private int dispatchType;
    private String userId;
    private String userAgent;
    private String ua;
    private int serviceAuthStatusAU;
    private Integer groupModifyPerm;
    private String xdmsFs2;
    private String aliasMdn;
    private int licenseType;
    private int isAuthUser;
    private String commandPackageCode;
    private int grpSublistId;
    private int isOSMAuthorize;
    private int mcpttCompliance;
    private String mcId;
    private String mcpttId;
    private String mcDataId;
    private String mcVideoId;
    private String userProfileId;
    private Integer userProfileIndex;
    private String userProfileFS2;
    private Long lastActivationTime;
    private String IMEI;
    private String clientPassword;
    private int vocoderId;
    private int swType;
    private int platformType;
    private int dynamicQosFlag;
    private String derivedKey;
    private Integer serviceStatusOp;
    private boolean upmCall;
    private Integer cameraType;

    private String oldActiveFs;

    private Integer isDefaultProfile;

    private Integer commonContact;

    private String deviceId;

    private Map<String, Object> packageInfo;

    private String extGatewayId;

    public String getOldActiveFs() {
        return oldActiveFs;
    }

    private String billingMDN;

    public void setOldActiveFs(String oldActiveFs) {
        this.oldActiveFs = oldActiveFs;
    }

    public KnCorpSubscriberDTO(String mdn) {
        this.mdn = mdn;
    }


    public KnCorpSubscriberDTO(String mdn, String name, int corpId) {
        this.mdn = mdn;
        this.name = name;
        this.corpId = corpId;
    }

    public KnCorpSubscriberDTO(String mdn, int grpSublistId, int corpId) {
        this.mdn = mdn;
        this.grpSublistId = grpSublistId;
        this.corpId = corpId;
    }

    public KnCorpSubscriberDTO(String mdn, String name) {
        this.mdn = mdn;
        this.name = name;
    }

    public KnCorpSubscriberDTO(String name, int contact_type) {
        this.name = name;
        this.contact_type = contact_type;
    }

    public KnCorpSubscriberDTO() {

    }


    public int getCorpId() {
        return corpId;
    }

    public void setCorpId(int corpId) {
        this.corpId = corpId;
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(int serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public int getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(int subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public boolean isExternalContact() {
        return externalContact;
    }

    public void setExternalContact(boolean externalContact) {
        this.externalContact = externalContact;
    }

    public int getGroupETag() {
        return groupETag;
    }

    public void setGroupETag(int groupETag) {
        this.groupETag = groupETag;
    }

    public int getMaxContactLimitFlag() {
        return maxContactLimitFlag;
    }

    public void setMaxContactLimitFlag(int maxContactLimitFlag) {
        this.maxContactLimitFlag = maxContactLimitFlag;
    }

    public long getEtag() {
        return etag;
    }

    public void setEtag(long etag) {
        this.etag = etag;
    }

    public int getContactCount() {
        return contactCount;
    }

    public void setContactCount(int contactCount) {
        this.contactCount = contactCount;
    }

    public int getClientType() {
        return clientType;
    }

    public void setClientType(int clientType) {
        this.clientType = clientType;
    }

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public Timestamp getActivationTimestamp() {
        return activationTimestamp;
    }

    public void setActivationTimestamp(Timestamp activationTimestamp) {
        this.activationTimestamp = activationTimestamp;
    }

    public int getParentId() {
        return parentId;
    }

    public void setParentId(int parentId) {
        this.parentId = parentId;
    }

    public boolean isNotfnCapabiliy() {
        return notfnCapabiliy;
    }

    public void setNotfnCapabiliy(boolean notfnCapabiliy) {
        this.notfnCapabiliy = notfnCapabiliy;
    }

    public String getPocHome() {
        return pocHome;
    }

    public void setPocHome(String pocHome) {
        this.pocHome = pocHome;
    }

    public String getPresenceHome() {
        return presenceHome;
    }

    public void setPresenceHome(String presenceHome) {
        this.presenceHome = presenceHome;
    }

    public String getOldName() {
        return oldName;
    }

    public void setOldName(String oldName) {
        this.oldName = oldName;
    }

    public Timestamp getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(Timestamp expiryTime) {
        this.expiryTime = expiryTime;
    }

    public String getSubscEmail() {
        return subscEmail;
    }

    public void setSubscEmail(String subscEmail) {
        this.subscEmail = subscEmail;
    }

    public int getClientPVmajorVer() {
        return clientPVmajorVer;
    }

    public void setClientPVmajorVer(int clientPVmajorVer) {
        this.clientPVmajorVer = clientPVmajorVer;
    }


    @Override
    public boolean equals(Object o) {

        if (!(o instanceof KnCorpSubscriberDTO)) {
            return false;
        }

        KnCorpSubscriberDTO that = (KnCorpSubscriberDTO) o;

        if (!mdn.equals(that.mdn)) {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        return mdn.hashCode();
    }

    public int getPamAccId() {
        return pamAccId;
    }

    public void setPamAccId(int pamAccId) {
        this.pamAccId = pamAccId;
    }

    public int compareTo(KnCorpSubscriberDTO subsDto) {
        String compMdn = subsDto.getMdn();
        if (mdn.equals(compMdn)) {
            return 0;
        }
        return -1;
    }

    public String getXdmsHome() {
        return xdmsHome;
    }


    public void setXdmsHome(String xdmsHome) {
        this.xdmsHome = xdmsHome;
    }

    public long getLastProfileUpdateTime() {
        return lastProfileUpdateTime;
    }


    public void setLastProfileUpdateTime(long lastProfileUpdateTime) {
        this.lastProfileUpdateTime = lastProfileUpdateTime;
    }

    public Integer getDispatchGrpmember() {
        return dispatchGrpmember;
    }

    public void setDispatchGrpmember(Integer dispatchGrpmember) {
        this.dispatchGrpmember = dispatchGrpmember;
    }

    public int getSubsType() {
        return subsType;
    }

    public void setSubsType(int subsType) {
        this.subsType = subsType;
    }

    public int getContact_type() {
        return contact_type;
    }

    public void setContact_type(int contact_type) {
        this.contact_type = contact_type;
    }

    public Map<String, Object> getCustomMap() {
        return customMap;
    }

    public void setCustomMap(Map<String, Object> customMap) {
        this.customMap = customMap;
    }

    public int getCallInitiatePermission() {
        return callInitiatePermission;
    }

    public void setCallInitiatePermission(int callInitiatePermission) {
        this.callInitiatePermission = callInitiatePermission;
    }

    public int getCallReceivePermission() {
        return callReceivePermission;
    }

    public void setCallReceivePermission(int callReceivePermission) {
        this.callReceivePermission = callReceivePermission;
    }

    public int getInCallPermission() {
        return inCallPermission;
    }

    public void setInCallPermission(int inCallPermission) {
        this.inCallPermission = inCallPermission;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getDispatchType() {
        return dispatchType;
    }

    public void setDispatchType(int dispatchType) {
        this.dispatchType = dispatchType;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getUa() {
        return ua;
    }

    public void setUa(String ua) {
        this.ua = ua;
    }

    public int getServiceAuthStatusAU() {
        return serviceAuthStatusAU;
    }

    public void setServiceAuthStatusAU(int serviceAuthStatusAU) {
        this.serviceAuthStatusAU = serviceAuthStatusAU;
    }

    public Integer getGroupModifyPerm() {
        return groupModifyPerm;
    }

    public int getLicenseType() { return licenseType; }

    public void setLicenseType(int licenseType) { this.licenseType = licenseType; }

    public String getSubsActiveFS2() {
        return subsActiveFS2;
    }

    public void setSubsActiveFS2(String subsActiveFS2) {
        this.subsActiveFS2 = subsActiveFS2;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public void setSubscriberFs2(String subscriberFs2) {
        this.subscriberFs2 = subscriberFs2;
    }

    public void setUserProfileId(String userProfileId) {
        this.userProfileId = userProfileId;
    }

    public void setMcpttCompliance(int mcpttCompliance) {
        this.mcpttCompliance = mcpttCompliance;
    }

    public void setCorpAdminFS1(String corpAdminFS1) {
        this.corpAdminFS1 = corpAdminFS1;
    }

    public void setCorpAdminFS2(String corpAdminFS2) {
        this.corpAdminFS2 = corpAdminFS2;
    }

    public String getCorpAdminFS2() {
        return corpAdminFS2;
    }
}
