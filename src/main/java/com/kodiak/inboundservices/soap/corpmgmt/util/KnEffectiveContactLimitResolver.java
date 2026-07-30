package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROPrimaryConfigDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.microservices.platform.logger.KnLogger;

/**
 * Resolves per-subscriber contact ceiling with a large-agency override.
 * Falls back to existing 1000-default behavior when dependencies are unavailable.
 */
public class KnEffectiveContactLimitResolver {
    private static final KnLogger knLogger = KnLogger.getLogger(KnEffectiveContactLimitResolver.class);

    private final KnTTROPrimaryConfigDAO primaryConfigDAO;
    private final KnTTROCorpInfoDAO corpInfoDAO;

    public KnEffectiveContactLimitResolver() {
        this.primaryConfigDAO = resolvePrimaryConfigDAO();
        this.corpInfoDAO = resolveCorpInfoDAO();
    }

    public KnEffectiveContactLimitResolver(KnTTROPrimaryConfigDAO primaryConfigDAO, KnTTROCorpInfoDAO corpInfoDAO) {
        this.primaryConfigDAO = primaryConfigDAO;
        this.corpInfoDAO = corpInfoDAO;
    }

    public int resolveEffectiveMax(String subscriberMdn, String corpId) {
        final String methodName = "resolveEffectiveMax(String, String)";
        int configuredLimit = getConfiguredCorpLimit(methodName);
        if (configuredLimit <= 0) {
            configuredLimit = Integer.parseInt(KnCorpServiceConstants.DEFAULT_FETCH_SIZE);
        }

        boolean largeAgencyEnabled = isLargeAgencyEnabled(methodName, subscriberMdn);
        int effectiveLimit = largeAgencyEnabled
                ? Math.max(configuredLimit, KnCorpServiceConstants.LARGE_AGENCY_CONTACT_LIMIT_INT)
                : configuredLimit;

        knLogger.info(methodName,
                "Resolved effective contact limit mdn/corp/largeAgency/effectiveLimit - ",
                subscriberMdn, corpId, largeAgencyEnabled, effectiveLimit);
        return effectiveLimit;
    }

    private int getConfiguredCorpLimit(String methodName) {
        if (primaryConfigDAO == null) {
            return Integer.parseInt(KnCorpServiceConstants.DEFAULT_FETCH_SIZE);
        }
        try {
            KnXDMSServiceConfigDTO config = primaryConfigDAO.retrieveXDMSServiceConfig();
            if (config != null && config.getMaxCorpContactsPerSubs() > 0) {
                return config.getMaxCorpContactsPerSubs();
            }
        } catch (Exception ex) {
            knLogger.warn(methodName, "Unable to read XDMS service config, using default contact limit", ex);
        }
        return Integer.parseInt(KnCorpServiceConstants.DEFAULT_FETCH_SIZE);
    }

    private boolean isLargeAgencyEnabled(String methodName, String subscriberMdn) {
        if (corpInfoDAO == null || subscriberMdn == null || subscriberMdn.trim().isEmpty()) {
            return false;
        }

        try {
            KnSubsProfileDTO subsProfileDTO = corpInfoDAO.getSubscriberProfile(subscriberMdn);
            if (subsProfileDTO == null || subsProfileDTO.getActiveFS2() == null) {
                return false;
            }
            return KnGeneralUtil.getFeatureBitValue(
                    subsProfileDTO.getActiveFS2(),
                    KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value());
        } catch (Exception ex) {
            knLogger.warn(methodName, "Unable to resolve large-agency feature bit, using configured limit", ex);
            return false;
        }
    }

    private KnTTROPrimaryConfigDAO resolvePrimaryConfigDAO() {
        try {
            return com.kodiak.microservices.platform.common.spring.ApplicationContextProvider
                    .getApplicationContext().getBean(KnTTROPrimaryConfigDAO.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private KnTTROCorpInfoDAO resolveCorpInfoDAO() {
        try {
            return com.kodiak.microservices.platform.common.spring.ApplicationContextProvider
                    .getApplicationContext().getBean(KnTTROCorpInfoDAO.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}

