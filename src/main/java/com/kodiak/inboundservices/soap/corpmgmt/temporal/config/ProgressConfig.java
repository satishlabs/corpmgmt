/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Progress tracking configuration for corporate hierarchy workflow.
 * Each processing stage has a defined weight that determines its share of the total progress.
 *
 */
public class ProgressConfig {

    /**
     * Processing stages in the workflow (in order of execution).
     */
    public enum ProcessingStage {
        INITIALIZATION,
        XDM_PROCESSING,
        AUTHZ_PROCESSING,
        CAT_SERVER_PROCESSING,
        FINALIZATION
    }

    /**
     * Weight allocation for each processing stage.
     * Weights are automatically normalized to 100% based on their sum.
     * <p>
     * Using relative values:
     * - INITIALIZATION: 5% (quick)
     * - XDM_PROCESSING: 80% (bulk of work - allocate/unallocate MDNs)
     * - AUTHZ_PROCESSING: 10% (authorization checks)
     * - FINALIZATION: 5% (summary logging)
     */
    private static final Map<ProcessingStage, Integer> STAGE_WEIGHTS = Map.of(
            ProcessingStage.INITIALIZATION, 1,
            ProcessingStage.XDM_PROCESSING, 3,
            ProcessingStage.AUTHZ_PROCESSING, 2,
            ProcessingStage.FINALIZATION, 1
    );

    private final Map<ProcessingStage, int[]> stageRanges;

    public ProgressConfig() {
        this.stageRanges = calculateStageRanges();
    }

    /**
     * Calculates progress ranges for each stage based on weights.
     * Returns a map where each stage has [startProgress, endProgress].
     */
    private Map<ProcessingStage, int[]> calculateStageRanges() {
        Map<ProcessingStage, int[]> ranges = new LinkedHashMap<>();

        // Calculate total weight for normalization
        int totalWeight = STAGE_WEIGHTS.values().stream().mapToInt(Integer::intValue).sum();

        int currentProgress = 0;
        for (ProcessingStage stage : ProcessingStage.values()) {
            int weight = STAGE_WEIGHTS.getOrDefault(stage, 0);
            int progressAllocation = (weight * 100) / totalWeight;

            int startProgress = currentProgress;
            int endProgress = currentProgress + progressAllocation;

            // Ensure last stage ends at 100
            if (stage == ProcessingStage.FINALIZATION) {
                endProgress = 100;
            }

            ranges.put(stage, new int[]{startProgress, endProgress});
            currentProgress = endProgress;
        }

        return ranges;
    }

    /**
     * Gets the start progress percentage for a stage.
     */
    public int getStartProgress(ProcessingStage stage) {
        return stageRanges.getOrDefault(stage, new int[]{0, 0})[0];
    }

    /**
     * Gets the end progress percentage for a stage.
     */
    public int getEndProgress(ProcessingStage stage) {
        return stageRanges.getOrDefault(stage, new int[]{0, 0})[1];
    }

    /**
     * Gets the progress range [start, end] for a stage.
     */
    public int[] getProgressRange(ProcessingStage stage) {
        return stageRanges.getOrDefault(stage, new int[]{0, 0});
    }
}

