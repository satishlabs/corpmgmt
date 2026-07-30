/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.configuration.refresh;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks Spring beans containing {@link Value @Value}-annotated fields so property
 * values can be refreshed at runtime from the external service properties file.
 */
@Component
public class ValueRefreshBeanPostProcessor implements BeanPostProcessor {

    private static final Logger logger = LoggerFactory.getLogger(ValueRefreshBeanPostProcessor.class);

    private final Map<String, TrackedBean> trackedBeans = new ConcurrentHashMap<>();

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        Class<?> targetClass = bean.getClass();
        List<ValueInjectionPoint> valueFields = new ArrayList<>();

        ReflectionUtils.doWithFields(targetClass, field -> {
            Value valueAnnotation = field.getAnnotation(Value.class);
            if (valueAnnotation != null) {
                field.setAccessible(true);
                valueFields.add(new ValueInjectionPoint(field, valueAnnotation.value()));
            }
        });

        if (!valueFields.isEmpty()) {
            trackedBeans.put(beanName, new TrackedBean(bean, valueFields));
            logger.info("Tracking bean '{}' ({}) with {} @Value field(s) for hot-reload",
                    beanName, targetClass.getSimpleName(), valueFields.size());
        }

        return bean;
    }

    public Map<String, TrackedBean> getTrackedBeans() {
        return Collections.unmodifiableMap(trackedBeans);
    }

    public static class TrackedBean {
        private final Object beanInstance;
        private final List<ValueInjectionPoint> injectionPoints;

        public TrackedBean(Object beanInstance, List<ValueInjectionPoint> injectionPoints) {
            this.beanInstance = beanInstance;
            this.injectionPoints = Collections.unmodifiableList(injectionPoints);
        }

        public Object getBeanInstance() {
            return beanInstance;
        }

        public List<ValueInjectionPoint> getInjectionPoints() {
            return injectionPoints;
        }
    }

    public static class ValueInjectionPoint {
        private final Field field;
        private final String expression;

        public ValueInjectionPoint(Field field, String expression) {
            this.field = field;
            this.expression = expression;
        }

        public Field getField() {
            return field;
        }

        public String getExpression() {
            return expression;
        }
    }
}
