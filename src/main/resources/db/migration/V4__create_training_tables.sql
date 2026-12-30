-- One row for each week a user has needed, with its own copy of the targets.
create table weekly_block (
    id         bigint generated always as identity primary key,
    user_id    bigint not null references app_user,
    start_date date not null check (extract(isodow from start_date) = 1),
    profile_id text not null references target_profile,
    unique (user_id, start_date)
);

create table weekly_block_target (
    block_id    bigint not null references weekly_block on delete cascade,
    modality_id text not null references modality,
    target      numeric not null check (target >= 0),
    primary key (block_id, modality_id)
);

-- Named training_session to keep it apart from spring_session, which holds sign-ins.
create table training_session (
    id           bigint generated always as identity primary key,
    user_id      bigint not null references app_user,
    session_date date not null,
    practice_id  text not null references practice,
    effort       numeric not null check (effort in (0.5, 1))
);

create index training_session_by_user_and_date on training_session (user_id, session_date);

-- The credits the user chose. There is no upper limit.
create table credit (
    session_id bigint not null references training_session on delete cascade,
    method_id  text not null references method,
    value      numeric not null check (value > 0),
    primary key (session_id, method_id)
);
