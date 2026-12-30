-- Modalities and methods come from docs/philosophy.md, practices from docs/activities.md,
-- and target profiles from specs/v1.md.

insert into modality (id, name, display_order) values
    ('conditioning', 'Conditioning', 1),
    ('strength',     'Strength',     2),
    ('power',        'Power',        3),
    ('joint-health', 'Joint health', 4);

-- Times and reps are examples for calibration. They never decide a score.
insert into method (id, modality_id, name, display_order, description, examples) values
    ('zone-2', 'conditioning', 'Zone 2', 1,
     'Easy and sustainable. You can hold a conversation, or breathe only through your nose.',
     'Often 30-45 minutes; a partial session might be 15-20'),
    ('tempo', 'conditioning', 'Tempo', 2,
     'Comfortably hard. You breathe through your mouth and manage a few words at most.',
     'Faster runs or fast jump rope, often 15-20 minutes, straight through or in chunks'),
    ('vo2max', 'conditioning', 'VO2max', 3,
     'All-out. Intensity matters, not duration.',
     'Max-effort sprints, even 8-20 seconds each; burpees'),

    ('knee-dominant', 'strength', 'Knee-dominant', 1, null, 'Squats, lunges'),
    ('hinge', 'strength', 'Hinge', 2, null, 'Deadlift variations'),
    ('push', 'strength', 'Push', 3, 'Upper-body pushing', null),
    ('pull', 'strength', 'Pull', 4, 'Upper-body pulling', null),
    ('rotational', 'strength', 'Rotational', 5,
     'Creating and resisting rotation through the trunk.',
     'Mace swings, landmine rotations, wood chops'),
    ('core-isolation', 'strength', 'Core isolation', 6,
     'Focused work to build the core muscles. Core worked through squats or deadlifts doesn''t count here.',
     'Hanging leg raises'),

    ('high-neural', 'power', 'High neural', 1,
     'Very high intensity. A few explosive reps or seconds, then you need to rest.',
     'Sprinting, plyometrics, high box jumps, heavy snatches, heavy mace swings'),
    ('mixed', 'power', 'Mixed', 2,
     'Still moving load fast, but at an intensity you can keep working at.',
     'Kettlebell complexes, landmine work, agility work'),

    ('elbow', 'joint-health', 'Elbow', 1, null, 'Banded pull-aparts, light club work'),
    ('shoulder', 'joint-health', 'Shoulder', 2, null, 'Light club work'),
    ('hip', 'joint-health', 'Hip', 3, null, 'Abductor and adductor work'),
    ('lower-back', 'joint-health', 'Lower back', 4, null,
     'Bodyweight back extensions through a full range of motion');

insert into practice (id, name, skill, display_order, extra_question, extra_method_id) values
    ('kettlebell-complexes',     'Kettlebell complexes',     true,   1, 'Any overhead pressing?', 'push'),
    ('mace-swings',              'Mace swings',              true,   2, null, null),
    ('sprints',                  'Sprints',                  false,  3, null, null),
    ('light-club-work',          'Light club work',          true,   4, null, null),
    ('jump-rope',                'Jump rope',                false,  5, null, null),
    ('heavy-snatches',           'Heavy snatches',           true,   6, null, null),
    ('burpees',                  'Burpees',                  false,  7, null, null),
    ('easy-run',                 'Easy run',                 false,  8, null, null),
    ('fast-run',                 'Fast run',                 false,  9, null, null),
    ('squats-and-lunges',        'Squats and lunges',        false, 10, null, null),
    ('deadlifts',                'Deadlifts',                false, 11, null, null),
    ('push-ups-and-bench-press', 'Push-ups and bench press', false, 12, null, null),
    ('pull-ups-and-rows',        'Pull-ups and rows',        false, 13, null, null),
    ('hanging-leg-raises',       'Hanging leg raises',       false, 14, null, null),
    ('plyometrics-and-jumps',    'Plyometrics and jumps',    false, 15, null, null),
    ('agility-work',             'Agility work',             false, 16, null, null),
    ('landmine-work',            'Landmine work',            true,  17, null, null),
    ('elbow-work',               'Elbow work',               false, 18, null, null),
    ('shoulder-work',            'Shoulder work',            false, 19, null, null),
    ('hip-work',                 'Hip work',                 false, 20, null, null),
    ('lower-back-work',          'Lower back work',          false, 21, null, null);

insert into practice_method (practice_id, position, method_id) values
    ('kettlebell-complexes', 1, 'mixed'),
    ('kettlebell-complexes', 2, 'tempo'),
    ('kettlebell-complexes', 3, 'hinge'),
    ('mace-swings', 1, 'high-neural'),
    ('mace-swings', 2, 'rotational'),
    ('mace-swings', 3, 'pull'),
    ('sprints', 1, 'high-neural'),
    ('sprints', 2, 'vo2max'),
    ('light-club-work', 1, 'zone-2'),
    ('light-club-work', 2, 'shoulder'),
    ('light-club-work', 3, 'elbow'),
    ('jump-rope', 1, 'tempo'),
    ('heavy-snatches', 1, 'high-neural'),
    ('heavy-snatches', 2, 'hinge'),
    ('burpees', 1, 'vo2max'),
    ('easy-run', 1, 'zone-2'),
    ('fast-run', 1, 'tempo'),
    ('squats-and-lunges', 1, 'knee-dominant'),
    ('deadlifts', 1, 'hinge'),
    ('push-ups-and-bench-press', 1, 'push'),
    ('pull-ups-and-rows', 1, 'pull'),
    ('hanging-leg-raises', 1, 'core-isolation'),
    ('plyometrics-and-jumps', 1, 'high-neural'),
    ('agility-work', 1, 'mixed'),
    ('landmine-work', 1, 'mixed'),
    ('landmine-work', 2, 'rotational'),
    ('elbow-work', 1, 'elbow'),
    ('shoulder-work', 1, 'shoulder'),
    ('hip-work', 1, 'hip'),
    ('lower-back-work', 1, 'lower-back');

insert into target_profile (id, name, display_order) values
    ('balanced', 'Balanced', 1),
    ('rehab',    'Rehab',    2);

insert into profile_target (profile_id, modality_id, target) values
    ('balanced', 'conditioning', 2),
    ('balanced', 'strength',     2),
    ('balanced', 'power',        2),
    ('balanced', 'joint-health', 2),
    ('rehab',    'conditioning', 2),
    ('rehab',    'strength',     1),
    ('rehab',    'power',        1),
    ('rehab',    'joint-health', 4);
