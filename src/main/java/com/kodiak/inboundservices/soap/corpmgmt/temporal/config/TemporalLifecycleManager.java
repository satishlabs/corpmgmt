/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.authz.AuthzActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.catServer.CatServerCallActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.xdm.XdmActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.child.CorpHierarchyChildWorkflowImpl;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.entity.CorpHierarchyWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.common.converter.DefaultDataConverter;
import io.temporal.common.converter.JacksonJsonPayloadConverter;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import io.temporal.worker.WorkerOptions;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Properties;

@Component
public class TemporalLifecycleManager {

    private static final Logger logger = LoggerFactory.getLogger(TemporalLifecycleManager.class);

    private static final String PROP_PLATFORM_AVAILABLE = "TEMPORAL_PLATFORM_AVAILABLE";
    private static final String PROP_SERVER_HOST = "TEMPORAL_SERVER_HOST";
    private static final String PROP_SERVER_PORT = "TEMPORAL_SERVER_PORT";
    private static final String PROP_NAMESPACE = "TEMPORAL_NAMESPACE";
    private static final String PROP_TASK_QUEUE = "TEMPORAL_WORKER_TASKQUEUE";
    private static final String PROP_MAX_WORKFLOW_TASKS = "TEMPORAL_WORKER_MAX_CONCURRENT_WORKFLOW_TASKS";
    private static final String PROP_MAX_ACTIVITY_TASKS = "TEMPORAL_WORKER_MAX_CONCURRENT_ACTIVITY_TASKS";

    private static volatile TemporalLifecycleManager instance;

    private final XdmActivity xdmActivity;
    private final AuthzActivity authzActivity;
    private final CatServerCallActivity catServerCallActivity;
    private final Path propertiesFilePath;

    private volatile WorkflowServiceStubs serviceStubs;
    private volatile WorkflowClient workflowClient;
    private volatile WorkerFactory workerFactory;
    private volatile boolean running = false;
    private volatile TemporalPropertySnapshot lastSnapshot = TemporalPropertySnapshot.EMPTY;

    @Autowired
    public TemporalLifecycleManager(XdmActivity xdmActivity,
                                    AuthzActivity authzActivity,
                                    CatServerCallActivity catServerCallActivity) {
        this.xdmActivity = xdmActivity;
        this.authzActivity = authzActivity;
        this.catServerCallActivity = catServerCallActivity;
        this.propertiesFilePath = resolvePropertiesFilePath();
    }

    @PostConstruct
    public void init() {
        instance = this;
        logger.info("TemporalLifecycleManager initialized. Properties file: {}", propertiesFilePath);
        reconcile();
    }

    @PreDestroy
    public void destroy() {
        if (running) {
            stopTemporal();
        }
    }

    public synchronized void reconcile() {
        TemporalPropertySnapshot current = readPropertiesFromDisk();
        if (current == null) {
            logger.warn("Could not read properties file. Skipping Temporal reconciliation.");
            return;
        }

        boolean wasEnabled = lastSnapshot.isEnabled();
        boolean isEnabled = current.isEnabled();

        if (!wasEnabled && isEnabled) {
            logger.info("TEMPORAL_PLATFORM_AVAILABLE changed: 0 -> 1. Starting Temporal infrastructure...");
            startTemporal(current);
            if (running) {
                lastSnapshot = current;
            }
        } else if (wasEnabled && !isEnabled) {
            logger.info("TEMPORAL_PLATFORM_AVAILABLE changed: 1 -> 0. Stopping Temporal infrastructure...");
            stopTemporal();
            lastSnapshot = current;
        } else if (isEnabled && running && !current.connectionEquals(lastSnapshot)) {
            logger.info("Temporal configuration changed while running. Restarting Temporal infrastructure...");
            stopTemporal();
            startTemporal(current);
            if (running) {
                lastSnapshot = current;
            }
        } else if (isEnabled && !running) {
            logger.info("Temporal flag is ON but infrastructure is not running. Retrying startup...");
            startTemporal(current);
            if (running) {
                lastSnapshot = current;
            }
        } else if (!isEnabled) {
            lastSnapshot = current;
        }
    }

    public static TemporalLifecycleManager getInstance() {
        return instance;
    }

    public WorkflowClient getWorkflowClient() {
        return workflowClient;
    }

    public String getTaskQueue() {
        return running ? lastSnapshot.taskQueue : null;
    }

    public boolean isRunning() {
        return running;
    }

    private void startTemporal(TemporalPropertySnapshot props) {
        try {
            logger.info("========================================");
            logger.info("Starting Temporal Infrastructure");
            logger.info("========================================");
            logger.info("Host: {}:{}", props.host, props.port);
            logger.info("Namespace: {}", props.namespace);
            logger.info("Task Queue: {}", props.taskQueue);
            logger.info("Max Concurrent Workflow Tasks: {}", props.maxWorkflowTasks);
            logger.info("Max Concurrent Activity Tasks: {}", props.maxActivityTasks);

            String target = String.format("%s:%s", props.host, props.port);
            WorkflowServiceStubsOptions stubsOptions = WorkflowServiceStubsOptions.newBuilder()
                    .setTarget(target)
                    .build();
            serviceStubs = WorkflowServiceStubs.newServiceStubs(stubsOptions);

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            DefaultDataConverter converter = DefaultDataConverter.newDefaultInstance()
                    .withPayloadConverterOverrides(new JacksonJsonPayloadConverter(objectMapper));
            WorkflowClientOptions clientOptions = WorkflowClientOptions.newBuilder()
                    .setNamespace(props.namespace)
                    .setDataConverter(converter)
                    .build();
            workflowClient = WorkflowClient.newInstance(serviceStubs, clientOptions);

            workerFactory = WorkerFactory.newInstance(workflowClient);
            WorkerOptions workerOptions = WorkerOptions.newBuilder()
                    .setMaxConcurrentWorkflowTaskExecutionSize(Integer.parseInt(props.maxWorkflowTasks))
                    .setMaxConcurrentActivityExecutionSize(Integer.parseInt(props.maxActivityTasks))
                    .build();
            Worker worker = workerFactory.newWorker(props.taskQueue, workerOptions);

            worker.registerWorkflowImplementationTypes(
                    CorpHierarchyWorkflowImpl.class,
                    CorpHierarchyChildWorkflowImpl.class
            );
            worker.registerActivitiesImplementations(xdmActivity, authzActivity, catServerCallActivity);

            workerFactory.start();
            running = true;

            logger.info("========================================");
            logger.info("Temporal Infrastructure Started Successfully!");
            logger.info("========================================");
        } catch (Exception e) {
            logger.error("========================================");
            logger.error("FAILED to start Temporal Infrastructure!");
            logger.error("========================================");
            logger.error("Error: {}", e.getMessage(), e);
            cleanupPartialState();
            running = false;
        }
    }

    private void stopTemporal() {
        logger.info("Stopping Temporal Infrastructure...");

        if (workerFactory != null) {
            try {
                workerFactory.shutdownNow();
                logger.info("  WorkerFactory shut down");
            } catch (Exception e) {
                logger.warn("  Error shutting down WorkerFactory: {}", e.getMessage());
            }
            workerFactory = null;
        }

        if (serviceStubs != null) {
            try {
                serviceStubs.shutdownNow();
                logger.info("  WorkflowServiceStubs shut down");
            } catch (Exception e) {
                logger.warn("  Error shutting down WorkflowServiceStubs: {}", e.getMessage());
            }
            serviceStubs = null;
        }

        workflowClient = null;
        running = false;
        logger.info("Temporal Infrastructure Stopped.");
    }

    private void cleanupPartialState() {
        try {
            if (workerFactory != null) {
                workerFactory.shutdownNow();
            }
        } catch (Exception ignored) {
        }
        try {
            if (serviceStubs != null) {
                serviceStubs.shutdownNow();
            }
        } catch (Exception ignored) {
        }
        workerFactory = null;
        serviceStubs = null;
        workflowClient = null;
    }

    private TemporalPropertySnapshot readPropertiesFromDisk() {
        if (propertiesFilePath == null || !propertiesFilePath.toFile().exists()) {
            logger.debug("Properties file not found: {}", propertiesFilePath);
            return null;
        }

        try (FileInputStream fis = new FileInputStream(propertiesFilePath.toFile())) {
            Properties props = new Properties();
            props.load(fis);

            return new TemporalPropertySnapshot(
                    props.getProperty(PROP_PLATFORM_AVAILABLE, "0"),
                    props.getProperty(PROP_SERVER_HOST, ""),
                    props.getProperty(PROP_SERVER_PORT, "7233"),
                    props.getProperty(PROP_NAMESPACE, "default"),
                    props.getProperty(PROP_TASK_QUEUE, ""),
                    props.getProperty(PROP_MAX_WORKFLOW_TASKS, "200"),
                    props.getProperty(PROP_MAX_ACTIVITY_TASKS, "200")
            );
        } catch (IOException e) {
            logger.error("Failed to read properties file: {}", e.getMessage(), e);
            return null;
        }
    }

    private static Path resolvePropertiesFilePath() {
        String activeReleaseDir = System.getProperty("activeReleaseDir",
                System.getProperty("activeRelDir", "/DG/activeRelease/dat"));
        String serviceConfigFile = System.getProperty("serviceConfigurationFile",
                "CORPSOAPMgmt.properties");
        return Paths.get(activeReleaseDir, serviceConfigFile);
    }

    /**
     * Reads a single property value directly from the properties file on disk.
     *
     * <p>Intended for workflow code that needs a deterministic snapshot via
     * {@code Workflow.sideEffect(...)} and cannot rely on Spring injection.</p>
     */
    public static String readPropertyFromDisk(String key, String defaultValue) {
        Path path = resolvePropertiesFilePath();
        if (path == null || !path.toFile().exists()) {
            return defaultValue;
        }
        try (FileInputStream fis = new FileInputStream(path.toFile())) {
            Properties props = new Properties();
            props.load(fis);
            return props.getProperty(key, defaultValue);
        } catch (IOException e) {
            logger.warn("Failed to read property '{}' from disk: {}", key, e.getMessage());
            return defaultValue;
        }
    }

    static class TemporalPropertySnapshot {
        static final TemporalPropertySnapshot EMPTY =
                new TemporalPropertySnapshot("0", "", "7233", "default", "", "200", "200");

        final String platformAvailable;
        final String host;
        final String port;
        final String namespace;
        final String taskQueue;
        final String maxWorkflowTasks;
        final String maxActivityTasks;

        TemporalPropertySnapshot(String platformAvailable, String host, String port,
                                 String namespace, String taskQueue,
                                 String maxWorkflowTasks, String maxActivityTasks) {
            this.platformAvailable = platformAvailable;
            this.host = host;
            this.port = port;
            this.namespace = namespace;
            this.taskQueue = taskQueue;
            this.maxWorkflowTasks = maxWorkflowTasks;
            this.maxActivityTasks = maxActivityTasks;
        }

        boolean isEnabled() {
            return "1".equals(platformAvailable);
        }

        boolean connectionEquals(TemporalPropertySnapshot other) {
            return Objects.equals(host, other.host)
                    && Objects.equals(port, other.port)
                    && Objects.equals(namespace, other.namespace)
                    && Objects.equals(taskQueue, other.taskQueue)
                    && Objects.equals(maxWorkflowTasks, other.maxWorkflowTasks)
                    && Objects.equals(maxActivityTasks, other.maxActivityTasks);
        }
    }
}
