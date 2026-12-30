-- The web app gives each new entry an ID, so saving it again after a lost reply doesn't log it twice.
alter table training_session add column entry_id uuid not null;
alter table training_session add unique (user_id, entry_id);
