package com.startupcrm.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.funnel.FunnelStage;
import com.startupcrm.backend.tag.Tag;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRole;

import jakarta.persistence.EntityManager;

@Component
@Profile("!prod")
public class LocalDataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(LocalDataSeeder.class);

	private final EntityManager entityManager;
	private final PasswordEncoder passwordEncoder;
	private final TransactionTemplate transactionTemplate;

	public LocalDataSeeder(
			EntityManager entityManager,
			PasswordEncoder passwordEncoder,
			PlatformTransactionManager transactionManager) {
		this.entityManager = entityManager;
		this.passwordEncoder = passwordEncoder;
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	@Override
	public void run(ApplicationArguments args) {
		transactionTemplate.executeWithoutResult(status -> seed());
	}

	private void seed() {
		Long companies = entityManager
				.createQuery("select count(c) from Company c", Long.class)
				.getSingleResult();

		if (companies > 0) {
			log.info("Local seed skipped: database already has data.");
			return;
		}

		Company company = new Company();
		company.setName("Empresa Demo");
		company.setSlug("empresa-demo");
		company.setTimezone("America/Bogota");
		entityManager.persist(company);

		stage(company, "Nuevo", 1, false, false);
		stage(company, "Contactado", 2, false, false);
		stage(company, "En negociación", 3, false, false);
		stage(company, "Ganado", 4, true, false);
		stage(company, "Perdido", 5, false, true);

		user(company, "admin@startupcrm.dev", "Admin123!", "Alex Administrador", UserRole.ADMIN);
		user(company, "agent@startupcrm.dev", "Agent123!", "Sam Agente", UserRole.AGENT);

		tag(company, "Prioridad", "#DC2626");
		tag(company, "Demo agendada", "#2563EB");
		tag(company, "Inbound", "#0891B2");
		tag(company, "Renovación", "#7C3AED");

		entityManager.flush();
		log.info("Local seed created: admin@startupcrm.dev / Admin123! and agent@startupcrm.dev / Agent123!");
	}

	private void stage(Company company, String name, int position, boolean won, boolean lost) {
		FunnelStage stage = new FunnelStage();
		stage.setCompany(company);
		stage.setName(name);
		stage.setPosition(position);
		stage.setWon(won);
		stage.setLost(lost);
		entityManager.persist(stage);
	}

	private void user(Company company, String email, String rawPassword, String fullName, UserRole role) {
		User user = new User();
		user.setCompany(company);
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(rawPassword));
		user.setFullName(fullName);
		user.setRole(role);
		entityManager.persist(user);
	}

	private void tag(Company company, String name, String color) {
		Tag tag = new Tag();
		tag.setCompany(company);
		tag.setName(name);
		tag.setColor(color);
		entityManager.persist(tag);
	}
}
