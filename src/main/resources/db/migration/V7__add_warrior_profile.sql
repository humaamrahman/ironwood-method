-- For stretches when someone feels strong and can recover from more. Targets come from specs/v1.md.
insert into target_profile (id, name, display_order) values
    ('warrior', 'Warrior', 3);

insert into profile_target (profile_id, modality_id, target) values
    ('warrior', 'conditioning', 3),
    ('warrior', 'strength',     3),
    ('warrior', 'power',        3),
    ('warrior', 'joint-health', 2);
