package com.startupcrm.backend.dashboard;

import java.util.Map;

public record MessagesSeriesPoint(
		String date,
		Map<String, Long> series) {
}
