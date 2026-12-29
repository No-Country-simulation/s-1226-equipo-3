package com.startupcrm.backend.dashboard;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.contact.ContactType;
import com.startupcrm.backend.conversation.Channel;
import com.startupcrm.backend.conversation.Direction;
import com.startupcrm.backend.conversation.Message;
import com.startupcrm.backend.conversation.MessageRepository;
import com.startupcrm.backend.task.Task;
import com.startupcrm.backend.task.TaskRepository;
import com.startupcrm.backend.task.TaskStatus;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard")
public class DashboardController {
	private final DashboardService service;
	private final ContactRepository contacts;
	private final MessageRepository messages;
	private final TaskRepository tasks;
	private final UserRepository users;

	public DashboardController(DashboardService service, ContactRepository contacts, MessageRepository messages,
			TaskRepository tasks, UserRepository users) {
		this.service = service;
		this.contacts = contacts;
		this.messages = messages;
		this.tasks = tasks;
		this.users = users;
	}

	@GetMapping("/summary")
	public DashboardSummary summary(@AuthenticationPrincipal UserPrincipal principal) {
		return service.summary(principal.companyId());
	}

	@GetMapping("/funnel")
	public List<FunnelCount> funnel(@AuthenticationPrincipal UserPrincipal principal) {
		return service.funnel(principal.companyId());
	}

	@GetMapping("/messages-series")
	@Transactional(readOnly = true)
	public List<MessagesSeriesPoint> messagesSeries(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String to,
			@RequestParam(required = false) Long agentId,
			@RequestParam(required = false) String channel) {
		OffsetDateTime fromDt = from == null ? null : OffsetDateTime.parse(from);
		OffsetDateTime toDt = to == null ? null : OffsetDateTime.parse(to);
		Channel ch = channel == null ? null : Channel.valueOf(channel.toUpperCase());

		List<Message> all = messages.findByCompanyIdAndFilters(principal.companyId(), fromDt, toDt, agentId, ch);

		Map<String, Map<String, Long>> byDay = new TreeMap<>();
		for (Message m : all) {
			String day = m.getCreatedAt() == null ? m.getSentAt() != null ? m.getSentAt().toLocalDate().toString()
					: m.getReceivedAt() != null ? m.getReceivedAt().toLocalDate().toString()
							: OffsetDateTime.now().toLocalDate().toString()
					: m.getCreatedAt().toLocalDate().toString();
			String series = seriesKey(m.getDirection(), ch == null ? m.getConversation().getChannel() : ch);
			byDay.computeIfAbsent(day, k -> new TreeMap<>()).merge(series, 1L, Long::sum);
		}

		return byDay.entrySet().stream()
				.map(entry -> new MessagesSeriesPoint(entry.getKey(), entry.getValue()))
				.collect(Collectors.toList());
	}

	private String seriesKey(Direction direction, Channel channel) {
		String dir = direction == Direction.OUTBOUND ? "Env." : "Rec.";
		String ch = channel == Channel.WHATSAPP ? "WA" : "Correo";
		return ch + " " + dir;
	}

	@GetMapping("/agents-performance")
	@Transactional(readOnly = true)
	public List<AgentPerformanceRow> agentsPerformance(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String to,
			@RequestParam(required = false) String channel) {
		Channel ch = channel == null ? null : Channel.valueOf(channel.toUpperCase());
		List<User> activeUsers = users.findByCompanyId(principal.companyId(),
				org.springframework.data.domain.Pageable.unpaged()).getContent().stream()
				.filter(User::isActive).collect(Collectors.toList());

		return activeUsers.stream().map(user -> {
			List<Contact> allContacts = contacts.findByCompanyIdAndDeletedAtIsNull(principal.companyId());
			long assignedContacts = allContacts.stream()
					.filter(c -> c.getAssignedTo() != null && c.getAssignedTo().getId().equals(user.getId())).count();

			long messagesSent = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.OUTBOUND, ch == null ? Channel.WHATSAPP : ch)
					+ messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.OUTBOUND, ch == null ? Channel.EMAIL : ch);

			if (ch != null) {
				messagesSent = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
						Direction.OUTBOUND, ch);
			}

			long outbound = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.OUTBOUND, ch == null ? Channel.WHATSAPP : ch)
					+ messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.OUTBOUND, ch == null ? Channel.EMAIL : ch);
			if (ch != null) {
				outbound = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
						Direction.OUTBOUND, ch);
			}
			long inbound = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.INBOUND, ch == null ? Channel.WHATSAPP : ch)
					+ messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
					Direction.INBOUND, ch == null ? Channel.EMAIL : ch);
			if (ch != null) {
				inbound = messages.countByCompanyIdAndDirectionAndChannel(principal.companyId(),
						Direction.INBOUND, ch);
			}
			double responseRate = inbound == 0 ? 0.0 : Math.min(1.0, (double) outbound / inbound);

			List<Task> userTasks = tasks.findByCompanyIdAndDeletedAtIsNull(principal.companyId(),
					org.springframework.data.domain.Pageable.unpaged()).getContent().stream()
					.filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(user.getId())).collect(Collectors.toList());
			long completed = userTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
			double onTimeTasksRate = 0.0;
			if (completed > 0) {
				long onTime = userTasks.stream()
						.filter(t -> t.getStatus() == TaskStatus.COMPLETED)
						.filter(t -> t.getDueAt() != null && t.getCompletedAt() != null
								&& !t.getCompletedAt().isAfter(t.getDueAt()))
						.count();
				onTimeTasksRate = (double) onTime / completed;
			}

			return new AgentPerformanceRow(user.getId(), user.getFullName(), user.getRole().name(),
					assignedContacts, messagesSent, responseRate, onTimeTasksRate);
		}).collect(Collectors.toList());
	}

	@GetMapping("/export")
	public ResponseEntity<Void> export(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "csv") String format,
			HttpServletResponse response) {
		if (!"csv".equalsIgnoreCase(format)) {
			return ResponseEntity.badRequest().build();
		}
		response.setContentType("text/csv");
		response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-startup-crm.csv");
		try {
			java.io.PrintWriter writer = response.getWriter();
			writer.println("Metrica,Valor");
			DashboardSummary s = service.summary(principal.companyId());
			writer.println("Contactos activos," + s.activeContacts());
			writer.println("Leads," + s.leads());
			writer.println("Clientes," + s.customers());
			writer.println("Mensajes enviados," + s.messagesSent());
			writer.println("Tasa de respuesta," + String.format(Locale.ROOT, "%.2f", s.responseRate()));
			writer.println("Tareas vencidas," + s.overdueTasks());
			writer.flush();
		} catch (Exception e) {
			return ResponseEntity.internalServerError().build();
		}
		return ResponseEntity.ok().build();
	}
}
