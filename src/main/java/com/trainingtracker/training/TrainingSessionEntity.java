package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.trainingtracker.domain.Credit;
import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.Session;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "training_session")
class TrainingSessionEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private long userId;

	private UUID entryId;

	private LocalDate sessionDate;

	private String practiceId;

	private BigDecimal effort;

	private String note;

	@ElementCollection
	@CollectionTable(name = "credit", joinColumns = @JoinColumn(name = "session_id"))
	@MapKeyColumn(name = "method_id")
	@Column(name = "value")
	private Map<String, BigDecimal> credits = new HashMap<>();

	protected TrainingSessionEntity() {
	}

	TrainingSessionEntity(long userId, SessionDetails details) {
		this.userId = userId;
		this.entryId = details.entryId();
		update(details);
	}

	void update(SessionDetails details) {
		this.sessionDate = details.date();
		this.practiceId = details.practiceId();
		this.effort = details.effort();
		this.note = details.note();
		this.credits.keySet().retainAll(details.credits().keySet());
		this.credits.putAll(details.credits());
	}

	/** Credits come out in the order the methods are given. */
	LoggedSession toLoggedSession(Map<String, Practice> practices, List<Method> methods) {
		List<Credit> chosen = methods.stream()
			.filter(method -> credits.containsKey(method.id()))
			.map(method -> new Credit(method, credits.get(method.id())))
			.toList();
		return new LoggedSession(id, practices.get(practiceId), effort, new Session(sessionDate, chosen), note);
	}

}
