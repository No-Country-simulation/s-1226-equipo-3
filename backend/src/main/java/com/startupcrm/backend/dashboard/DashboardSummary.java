package com.startupcrm.backend.dashboard;

public record DashboardSummary(
		long activeContacts,
		long leads,
		long customers,
		long messagesSent,
		double responseRate,
		long overdueTasks) {
}
