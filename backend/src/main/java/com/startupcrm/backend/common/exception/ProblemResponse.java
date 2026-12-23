package com.startupcrm.backend.common.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.startupcrm.backend.common.TraceIdFilter;

public record ProblemResponse(
		String type,
		String title,
		int status,
		String detail,
		String instance,
		String code,
		List<FieldErrorDetail> errors,
		String traceId) {

	public static ProblemResponse of(
			HttpStatus status,
			String code,
			String detail,
			String instance,
			List<FieldErrorDetail> errors) {
		return new ProblemResponse(
				"about:blank",
				status.getReasonPhrase(),
				status.value(),
				detail,
				instance,
				code,
				errors == null ? List.of() : errors,
				TraceIdFilter.currentTraceId());
	}
}
