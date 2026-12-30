-- The starting data that every user shares. User data gets its own tables later.

create table modality (
    id            text primary key,
    name          text not null unique,
    display_order integer not null unique
);

create table method (
    id            text primary key,
    modality_id   text not null references modality,
    name          text not null,
    description   text,
    examples      text,
    display_order integer not null,
    unique (modality_id, name),
    unique (modality_id, display_order),
    check (description is not null or examples is not null)
);

-- Answering yes to the extra question adds a credit for the extra method.
create table practice (
    id              text primary key,
    name            text not null unique,
    skill           boolean not null,
    extra_question  text,
    extra_method_id text references method,
    display_order   integer not null unique,
    check ((extra_question is null) = (extra_method_id is null))
);

-- The methods a practice credits by default, main benefit first.
create table practice_method (
    practice_id text not null references practice,
    method_id   text not null references method,
    position    integer not null,
    primary key (practice_id, method_id),
    unique (practice_id, position)
);

create table target_profile (
    id            text primary key,
    name          text not null unique,
    display_order integer not null unique
);

-- Targets are suggested floors, never limits.
create table profile_target (
    profile_id  text not null references target_profile,
    modality_id text not null references modality,
    target      numeric not null check (target >= 0),
    primary key (profile_id, modality_id)
);
