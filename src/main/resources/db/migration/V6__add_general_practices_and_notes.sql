-- General entries for training that isn't listed. Joint health already has its own.
insert into practice (id, name, skill, display_order) values
    ('other-zone-2',         'Other Zone 2',         false, 22),
    ('other-tempo',          'Other tempo',          false, 23),
    ('other-vo2max',         'Other VO2max',         false, 24),
    ('other-knee-dominant',  'Other knee-dominant',  false, 25),
    ('other-hinge',          'Other hinge',          false, 26),
    ('other-push',           'Other push',           false, 27),
    ('other-pull',           'Other pull',           false, 28),
    ('other-rotational',     'Other rotational',     false, 29),
    ('other-core-isolation', 'Other core isolation', false, 30),
    ('other-high-neural',    'Other high neural',    false, 31),
    ('other-mixed',          'Other mixed',          false, 32);

insert into practice_method (practice_id, position, method_id) values
    ('other-zone-2',         1, 'zone-2'),
    ('other-tempo',          1, 'tempo'),
    ('other-vo2max',         1, 'vo2max'),
    ('other-knee-dominant',  1, 'knee-dominant'),
    ('other-hinge',          1, 'hinge'),
    ('other-push',           1, 'push'),
    ('other-pull',           1, 'pull'),
    ('other-rotational',     1, 'rotational'),
    ('other-core-isolation', 1, 'core-isolation'),
    ('other-high-neural',    1, 'high-neural'),
    ('other-mixed',          1, 'mixed');

-- Whatever the user wants to remember, such as "ab wheel".
alter table training_session add column note text;
