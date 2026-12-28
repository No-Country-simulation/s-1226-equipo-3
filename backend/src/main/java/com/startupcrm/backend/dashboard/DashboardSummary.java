package com.startupcrm.backend.dashboard;

public record DashboardSummary(
		long activeContacts,
		long leads,
		long customers,
		long messagesSent,
		double responseRate,
		long overdueTasks,
		long messagesWhatsappSent,
		long messagesWhatsappReceived,
		long messagesEmailSent,
		long messagesEmailReceived,
		double firstResponseMinutes,
		int slaTargetMinutes,
		double conversionRate,
		double onTimeTasksRate) {
}
