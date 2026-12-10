package com.devpulse.devpulse.ingestion.dto;

import java.util.List;

public record SyncBatchReportResponse(
        int configsProcessed,
        int totalCardsCreated,
        int totalCardsSkipped,
        int quotaUnitsUsedThisRun,
        int quotaUnitsUsedToday,
        int dailyQuotaLimit,
        List<String> notes
) {}