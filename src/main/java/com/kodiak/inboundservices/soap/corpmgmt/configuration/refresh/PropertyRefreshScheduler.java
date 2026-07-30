/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.configuration.refresh;

import com.kodiak.inboundservices.soap.corpmgmt.configuration.refresh.ValueRefreshBeanPostProcessor.TrackedBean;
import com.kodiak.inboundservices.soap.corpmgmt.configuration.refresh.ValueRefreshBeanPostProcessor.ValueInjectionPoint;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.config.TemporalLifecycleManager;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Scheduled component that reloads the external service properties file, refreshes
 * {@code @Value} fields, and reconciles the Temporal runtime on each tick.
 */
@Component
@ConditionalOnProperty(name = "app.properties.hot-reload.enabled", havingValue = "true", matchIfMissing = true)
public class PropertyRefreshScheduler implements EnvironmentAware {

    private static final Logger logger = LoggerFactory.getLogger(PropertyRefreshScheduler.class);
    private static final String RELOADED_PROPERTY_SOURCE_NAME = "hotReloadedProperties";

    private final ValueRefreshBeanPostProcessor beanPostProcessor;
    private final ConfigurableBeanFactory beanFactory;
    private final TemporalLifecycleManager temporalLifecycleManager;

    private ConfigurableEnvironment environment;
    private final Path propertiesFilePath;
    private final Map<String, String> lastKnownValues = new HashMap<>();
    private volatile boolean initialized = false;

    public PropertyRefreshScheduler(ValueRefreshBeanPostProcessor beanPostProcessor,
                                    ConfigurableBeanFactory beanFactory,
                                    TemporalLifecycleManager temporalLifecycleManager) {
        this.beanPostProcessor = beanPostProcessor;
        this.beanFactory = beanFactory;
        this.temporalLifecycleManager = temporalLifecycleManager;
        this.propertiesFilePath = resolvePropertiesFilePath();
    }

    @Override
    public void setEnvironment(Environment environment) {
        if (environment instanceof ConfigurableEnvironment configurableEnvironment) {
            this.environment = configurableEnvironment;
        }
    }

    @Scheduled(fixedDelayString = "${app.properties.hot-reload.interval-ms:30000}")
    public synchronized void checkAndRefreshProperties() {
        if (environment == null) {
            return;
        }

        if (!reloadPropertiesFileIntoEnvironment()) {
            return;
        }

        try {
            temporalLifecycleManager.reconcile();
        } catch (Exception e) {
            logger.error("Temporal reconciliation failed: {}", e.getMessage(), e);
        }

        Map<String, TrackedBean> trackedBeans = beanPostProcessor.getTrackedBeans();
        if (trackedBeans.isEmpty()) {
            return;
        }

        if (!initialized) {
            initializeSnapshot(trackedBeans);
            initialized = true;
            logger.info("Property hot-reload initialized. Tracking {} bean(s) for @Value changes.",
                    trackedBeans.size());
            return;
        }

        Map<String, Map<String, ValueChange>> changedBeans = detectChanges(trackedBeans);
        if (!changedBeans.isEmpty()) {
            logger.info("Detected property changes in {} bean(s). Applying hot-reload...",
                    changedBeans.size());
            applyChanges(changedBeans, trackedBeans);
        }
    }

    private boolean reloadPropertiesFileIntoEnvironment() {
        if (propertiesFilePath == null || !propertiesFilePath.toFile().exists()) {
            return false;
        }
        try (FileInputStream fis = new FileInputStream(propertiesFilePath.toFile())) {
            Properties props = new Properties();
            props.load(fis);

            MutablePropertySources sources = environment.getPropertySources();
            PropertiesPropertySource newSource =
                    new PropertiesPropertySource(RELOADED_PROPERTY_SOURCE_NAME, props);

            if (sources.contains(RELOADED_PROPERTY_SOURCE_NAME)) {
                sources.replace(RELOADED_PROPERTY_SOURCE_NAME, newSource);
            } else {
                sources.addFirst(newSource);
            }
            return true;
        } catch (IOException e) {
            logger.error("Failed to re-read properties file: {}", e.getMessage(), e);
            return false;
        }
    }

    private void initializeSnapshot(Map<String, TrackedBean> trackedBeans) {
        for (Map.Entry<String, TrackedBean> entry : trackedBeans.entrySet()) {
            for (ValueInjectionPoint ip : entry.getValue().getInjectionPoints()) {
                String key = entry.getKey() + "::" + ip.getField().getName();
                lastKnownValues.put(key, resolveExpression(ip.getExpression()));
            }
        }
    }

    private Map<String, Map<String, ValueChange>> detectChanges(Map<String, TrackedBean> trackedBeans) {
        Map<String, Map<String, ValueChange>> changed = new LinkedHashMap<>();
        for (Map.Entry<String, TrackedBean> entry : trackedBeans.entrySet()) {
            String beanName = entry.getKey();
            for (ValueInjectionPoint ip : entry.getValue().getInjectionPoints()) {
                String key = beanName + "::" + ip.getField().getName();
                String current = resolveExpression(ip.getExpression());
                String previous = lastKnownValues.get(key);
                if (!areEqual(previous, current)) {
                    changed.computeIfAbsent(beanName, k -> new LinkedHashMap<>())
                            .put(ip.getField().getName(), new ValueChange(ip, previous, current));
                }
            }
        }
        return changed;
    }

    private void applyChanges(Map<String, Map<String, ValueChange>> changedBeans,
                              Map<String, TrackedBean> trackedBeans) {
        for (Map.Entry<String, Map<String, ValueChange>> beanEntry : changedBeans.entrySet()) {
            String beanName = beanEntry.getKey();
            TrackedBean trackedBean = trackedBeans.get(beanName);
            Object beanInstance = trackedBean.getBeanInstance();

            logger.info("--- Refreshing bean: '{}' ({}) ---",
                    beanName, beanInstance.getClass().getSimpleName());

            for (Map.Entry<String, ValueChange> fieldEntry : beanEntry.getValue().entrySet()) {
                ValueChange change = fieldEntry.getValue();
                Field field = change.injectionPoint.getField();
                try {
                    Object resolved = beanFactory.resolveEmbeddedValue(change.injectionPoint.getExpression());
                    Object typed = convertValue(resolved, field.getType());

                    if (!injectViaSetter(beanInstance, field, typed)) {
                        field.set(beanInstance, typed);
                    }

                    String key = beanName + "::" + field.getName();
                    lastKnownValues.put(key, change.newValue);

                    logger.info("  [OK] {}.{}: '{}' -> '{}'",
                            beanInstance.getClass().getSimpleName(), field.getName(),
                            change.oldValue, change.newValue);
                } catch (Exception e) {
                    logger.error("  [FAIL] {}.{}: {}",
                            beanInstance.getClass().getSimpleName(), field.getName(), e.getMessage());
                }
            }
        }

        notifyDependentBeans(changedBeans, trackedBeans);
    }

    private void notifyDependentBeans(Map<String, Map<String, ValueChange>> changedBeans,
                                      Map<String, TrackedBean> trackedBeans) {
        for (Map.Entry<String, Map<String, ValueChange>> entry : changedBeans.entrySet()) {
            TrackedBean trackedBean = trackedBeans.get(entry.getKey());
            if (!(trackedBean.getBeanInstance() instanceof KnCorpSoapPropConf propConf)) {
                continue;
            }

            if (entry.getValue().containsKey("upgradeStatus")
                    || entry.getValue().containsKey("fromReleaseTagVersion")
                    || entry.getValue().containsKey("toReleaseTagVersion")) {
                try {
                    propConf.computeData();
                    logger.info("  [OK] KnCorpSoapPropConf.computeData() re-invoked");
                } catch (Exception e) {
                    logger.error("  [FAIL] Failed to recompute KnCorpSoapPropConf state: {}", e.getMessage());
                }
            }
        }
    }

    private boolean injectViaSetter(Object bean, Field field, Object value) {
        String setterName = "set" + Character.toUpperCase(field.getName().charAt(0)) + field.getName().substring(1);
        try {
            Method setter = bean.getClass().getMethod(setterName, field.getType());
            setter.invoke(bean, value);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        } catch (Exception e) {
            logger.warn("Setter {}.{}() failed, falling back to field access: {}",
                    bean.getClass().getSimpleName(), setterName, e.getMessage());
            return false;
        }
    }

    private String resolveExpression(String expression) {
        try {
            return beanFactory.resolveEmbeddedValue(expression);
        } catch (Exception e) {
            return null;
        }
    }

    private Object convertValue(Object value, Class<?> type) {
        if (value == null) return null;
        String s = value.toString();
        if (type == String.class) return s;
        if (type == int.class || type == Integer.class) return Integer.parseInt(s);
        if (type == long.class || type == Long.class) return Long.parseLong(s);
        if (type == double.class || type == Double.class) return Double.parseDouble(s);
        if (type == float.class || type == Float.class) return Float.parseFloat(s);
        if (type == boolean.class || type == Boolean.class) return Boolean.parseBoolean(s);
        return s;
    }

    private boolean areEqual(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    private Path resolvePropertiesFilePath() {
        String dir = System.getProperty("activeReleaseDir",
                System.getProperty("activeRelDir", "/DG/activeRelease/dat"));
        String file = System.getProperty("serviceConfigurationFile",
                "CORPSOAPMgmt.properties");
        Path path = Paths.get(dir, file);
        logger.info("Hot-reload properties file: {}", path);
        return path;
    }

    private static class ValueChange {
        final ValueInjectionPoint injectionPoint;
        final String oldValue;
        final String newValue;

        ValueChange(ValueInjectionPoint injectionPoint, String oldValue, String newValue) {
            this.injectionPoint = injectionPoint;
            this.oldValue = oldValue;
            this.newValue = newValue;
        }
    }
}
