-- The V2 taxonomy, agreed in docs/taxonomy.md. Credits come from docs/activities.md and descriptions from specs/v2.md.
-- IDs stay the same, and saved sessions hold their own credits, so nobody's training changes.

update modality set name = 'Joint health and mobility' where id = 'joint-health';

insert into method (id, modality_id, name, display_order, description, examples) values
    ('other-joint', 'joint-health', 'Other', 5,
     'Rehab or mobility work for any other joint, such as knees, ankles, wrists or neck, and mobility drills',
     'Knee, ankle, wrist or neck work, and mobility drills such as for the thoracic spine');

update method set description = new.description
from (values
    ('zone-2',         'Easy, steady work. You can hold a conversation'),
    ('tempo',          'Comfortably hard. You can only manage a few words'),
    ('vo2max',         'All-out efforts, however short'),
    ('knee-dominant',  'All kinds of squat and lunge variations'),
    ('hinge',          'Deadlift variations'),
    ('push',           'Upper-body pushing'),
    ('pull',           'Upper-body pulling'),
    ('rotational',     'Twisting, or resisting a twist, through your trunk'),
    ('core-isolation', 'Work aimed directly at your core, not core used in squats or deadlifts'),
    ('high-neural',    'Short, explosive bursts, then you need to rest'),
    ('mixed',          'Fast, powerful work at a pace you can keep going'),
    ('elbow',          'Rehab or mobility work for your elbows'),
    ('shoulder',       'Rehab or mobility work for your shoulders, including light clubs'),
    ('hip',            'Rehab or mobility work for your hips'),
    ('lower-back',     'Rehab or mobility work for your lower back')
) as new (id, description)
where method.id = new.id;

-- The app shows the description on its own, so every method needs one from now on.
alter table method alter column description set not null;

update method set examples = 'Banded pushdowns' where id = 'elbow';

-- The general joint entries move to the end, so that named practices come first under each joint.
update practice set name = new.name, display_order = new.display_order
from (values
    ('elbow-work',      'Other elbow work',      33),
    ('shoulder-work',   'Other shoulder work',   34),
    ('hip-work',        'Other hip work',        35),
    ('lower-back-work', 'Other lower back work', 36)
) as new (id, name, display_order)
where practice.id = new.id;

insert into practice (id, name, skill, display_order) values
    ('banded-pushdowns',             'Banded pushdowns',             false, 18),
    ('inner-and-outer-hip-work',     'Inner and outer hip work',     false, 19),
    ('back-extensions',              'Back extensions',              false, 20),
    ('other-joint-or-mobility-work', 'Other joint or mobility work', false, 37);

insert into practice_method (practice_id, position, method_id) values
    ('banded-pushdowns',             1, 'elbow'),
    ('inner-and-outer-hip-work',     1, 'hip'),
    ('back-extensions',              1, 'lower-back'),
    ('other-joint-or-mobility-work', 1, 'other-joint');

-- Light club work is mainly shoulder work and skill practice.
delete from practice_method where practice_id = 'light-club-work' and method_id in ('zone-2', 'elbow');
update practice_method set position = 1 where practice_id = 'light-club-work' and method_id = 'shoulder';
