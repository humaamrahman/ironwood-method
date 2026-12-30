package com.trainingtracker.account;

import java.time.ZoneId;

/** Someone with an account. A controller that asks for a User gets the person who is signed in. */
public record User(long id, String name, ZoneId timeZone) {
}
