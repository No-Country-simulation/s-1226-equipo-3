package com.startupcrm.backend.dashboard;

public record AgentPerformanceRow(
		Long userId,
		String name,
		String role,
		long assignedContacts,
		long messagesSent,
		double responseRate,
		double onTimeTasksRate) {
}
