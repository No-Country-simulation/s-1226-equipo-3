package com.startupcrm.backend.task.dto;

public record TaskSummaryResponse(
		long overdue,
		long today,
		long upcoming,
		long completed) {
}
