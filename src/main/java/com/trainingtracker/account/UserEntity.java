package com.trainingtracker.account;

import java.time.ZoneId;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_user")
class UserEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String googleSubject;

	private String name;

	private String timeZone;

	User toUser() {
		return new User(id, name, ZoneId.of(timeZone));
	}

}
