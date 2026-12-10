drop table if exists "advertisement" cascade;
drop table if exists "apply" cascade;
drop table if exists "comment" cascade;
drop table if exists "like" cascade;
drop table if exists "tag" cascade;
drop table if exists "flash" cascade;
drop table if exists "mumu_post_write_history" cascade;
drop table if exists "post" cascade;
drop table if exists "meeting_demand_comment_like" cascade;
drop table if exists "meeting_demand_comment_profile" cascade;
drop table if exists "meeting_demand_comment" cascade;
drop table if exists "mumu_text" cascade;
drop table if exists "meeting_demand_opened_notification" cascade;
drop table if exists "meeting_demand_wait_history" cascade;
drop table if exists "meeting_demand_wait" cascade;
drop table if exists "meeting_demand" cascade;
drop table if exists "dining_deletion_history" cascade;
drop table if exists "dining_attendance" cascade;
drop table if exists "dining_round" cascade;
drop table if exists "meeting" cascade;
drop table if exists "notice" cascade;
drop table if exists "report" cascade;
drop table if exists "user" cascade;
drop table if exists "co_leader" cascade;
drop table if exists "map_recommended" cascade;
drop table if exists "sopt_map" cascade;
drop table if exists "subway_station" cascade;

-- 테스트 컨텍스트마다 이 스크립트가 다시 실행되므로, 타입은 지우지 않고 없을 때만 만든다.
-- 매번 DROP 후 CREATE 하면 타입 OID 가 바뀌어, 먼저 뜬 컨텍스트의 커넥션이 옛 OID 를 참조하다
-- cache lookup failed for type 에러가 난다. 값을 추가할 때는 ALTER TYPE ... ADD VALUE 를 사용한다.
DO 'BEGIN CREATE TYPE meeting_joinableparts_enum AS ENUM (''PM'', ''DESIGN'', ''IOS'', ''ANDROID'', ''SERVER'', ''WEB''); EXCEPTION WHEN duplicate_object THEN NULL; END';

create table if not exists "user"
(
    id             serial
    constraint "PK_cace4a159ff9f2512dd42373760"
    primary key
    constraint "UQ_cace4a159ff9f2512dd42373760"
    unique,
    name           varchar not null,
    "profileImage" varchar,
    activities     jsonb,
    phone          varchar,
    "interestedKeywords" jsonb,
    "isAlarmed"    boolean default false,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists meeting_demand
(
    id                    serial
    primary key,
    "userId"              integer              not null
    constraint fk_meeting_demand_user
    references "user"
    on delete cascade,
    "shortIntro"          varchar(30)          not null,
    expectation           varchar(1000)        not null,
    status                varchar              not null default 'BEFORE_OPEN',
    "anonymousNickname"   varchar(30)          not null,
    "anonymousImageNumber" integer             not null,
    "meetingKeywordTypes" jsonb                not null,
    "joinInfo"            jsonb,
    "waitCount"           integer              not null default 0,
    "commentCount"        integer              not null default 0,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"   timestamp default CURRENT_TIMESTAMP
);

create table if not exists meeting_demand_wait
(
    id                 serial
    primary key,
    "meetingDemandId"  integer              not null
    constraint fk_meeting_demand_wait_demand
    references meeting_demand
    on delete cascade,
    "userId"           integer              not null
    constraint fk_meeting_demand_wait_user
    references "user"
    on delete cascade,
    "createdTimestamp" timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_meeting_demand_wait_demand_user"
    unique ("meetingDemandId", "userId")
);

create table if not exists meeting_demand_wait_history
(
    id                 serial
    primary key,
    "meetingDemandId"  integer              not null
    constraint fk_meeting_demand_wait_history_demand
    references meeting_demand
    on delete cascade,
    "userId"           integer              not null
    constraint fk_meeting_demand_wait_history_user
    references "user"
    on delete cascade,
    "createdTimestamp" timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_meeting_demand_wait_history_demand_user"
    unique ("meetingDemandId", "userId")
);

create index if not exists "meeting_demand_status_created_index"
    on meeting_demand (status, "createdTimestamp" desc, id desc);

create index if not exists "meeting_demand_wait_user_index"
    on meeting_demand_wait ("userId");

create index if not exists "meeting_demand_wait_history_user_index"
    on meeting_demand_wait_history ("userId");

create table if not exists meeting_demand_comment_profile
(
    id                     serial
    primary key,
    "meetingDemandId"      integer              not null
    constraint fk_meeting_demand_comment_profile_demand
    references meeting_demand
    on delete cascade,
    "userId"               integer              not null
    constraint fk_meeting_demand_comment_profile_user
    references "user"
    on delete cascade,
    "anonymousNickname"    varchar(30)          not null,
    "anonymousImageNumber" integer              not null,
    "createdTimestamp"     timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_meeting_demand_comment_profile_demand_user"
    unique ("meetingDemandId", "userId")
);

create table if not exists meeting_demand_comment
(
    id                  serial
    primary key,
    contents            varchar              not null,
    depth               integer   default 0  not null,
    "order"             integer   default 0  not null,
    "userId"            integer
    constraint fk_meeting_demand_comment_user
    references "user"
    on delete set null,
    "meetingDemandId"   integer              not null
    constraint fk_meeting_demand_comment_demand
    references meeting_demand
    on delete cascade,
    "likeCount"         integer   default 0  not null,
    "parentId"          integer,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP
);

create table if not exists meeting_demand_comment_like
(
    id                       serial
    primary key,
    "meetingDemandCommentId" integer              not null
    constraint fk_meeting_demand_comment_like_comment
    references meeting_demand_comment
    on delete cascade,
    "userId"                 integer              not null
    constraint fk_meeting_demand_comment_like_user
    references "user"
    on delete cascade,
    "createdTimestamp"       timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"      timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_meeting_demand_comment_like_comment_user"
    unique ("meetingDemandCommentId", "userId")
);

create index if not exists "meeting_demand_comment_demand_created_index"
    on meeting_demand_comment ("meetingDemandId", "createdTimestamp" asc);

create index if not exists "meeting_demand_comment_parent_index"
    on meeting_demand_comment ("parentId");

create index if not exists "meeting_demand_comment_user_index"
    on meeting_demand_comment ("userId");

create index if not exists "meeting_demand_comment_like_user_index"
    on meeting_demand_comment_like ("userId");

create table if not exists meeting
(
    id                            serial
    constraint "PK_dccaf9e4c0e39067d82ccc7bb83"
    primary key
    constraint "UQ_dccaf9e4c0e39067d82ccc7bb83"
    unique,
    "userId"                      integer   not null
    constraint "FK_854982a74818bb6307419e0e6b8"
    references "user"
    on delete cascade,
    "meetingDemandId"             integer
    constraint fk_meeting_meeting_demand
    references meeting_demand,
    title                         varchar   not null,
    "subTitle"                    varchar,
    category                      varchar   not null,
    "imageURL"                    jsonb     not null,
    "startDate"                   timestamp not null,
    "endDate"                     timestamp not null,
    capacity                      integer   not null,
    "desc"                        varchar   not null,
    "processDesc"                 varchar   not null,
    "mStartDate"                  timestamp not null,
    "mEndDate"                    timestamp not null,
    "leaderDesc"                  varchar,
    note                          varchar,
    "isMentorNeeded"              boolean   not null,
    "canJoinOnlyActiveGeneration" boolean   not null,
    "joinInfo"                    jsonb,
    "targetActiveGeneration"      integer,
    "joinableParts"               meeting_joinableparts_enum[],
    "createdGeneration"           integer   default 32,
    "diningEndedAt"               timestamp,
    "isDateModified"              boolean   default false not null,
    "isJoinablePartsModified"     boolean   default false not null,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create index if not exists "meeting_meeting_demand_index"
    on meeting ("meetingDemandId");

create table if not exists meeting_demand_opened_notification
(
    id                  serial
    primary key,
    "meetingId"         integer              not null
    constraint fk_meeting_demand_opened_notification_meeting
    references meeting
    on delete cascade,
    "sentAt"            timestamp,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_meeting_demand_opened_notification_meeting"
    unique ("meetingId")
);

create index if not exists "meeting_demand_opened_notification_sent_index"
    on meeting_demand_opened_notification ("sentAt");

create table if not exists co_leader
(
    id          serial
    primary key,
    "meetingId" integer not null
    constraint fk_meeting
    references meeting
    on delete cascade,
    "userId"    integer not null
    constraint fk_user
    references "user"
    on delete cascade,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP not null,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP not null
);

create table if not exists flash
(
    id                  serial
    primary key,
    "leaderUserId"      integer                                        not null,
    title               varchar(30)                                    not null,
    "desc"              text,
    "activityStartDate" timestamp                                      not null,
    "activityEndDate"   timestamp                                      not null,
    "flashPlace"        varchar(255),
    "minimumCapacity"   integer                                        not null,
    "maximumCapacity"   integer                                        not null,
    "imageURL"          jsonb,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP            not null,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP            not null,
    "createdGeneration" integer                                        not null,
    "flashTimingType"   varchar,
    "flashPlaceType"    varchar,
    "startDate"         timestamp                                      not null,
    "endDate"           timestamp                                      not null,
    "meetingId"         integer
    );

create table if not exists tag
(
    id                     serial
    primary key,
    "tagType"              varchar                        not null,
    "meetingId"            integer,
    "flashId"              integer,
    "welcomeMessageTypes"  jsonb,
    "meetingKeywordTypes"  jsonb,
    "createdTimestamp"     timestamp default CURRENT_TIMESTAMP not null,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP not null
);

create table if not exists apply
(
    id            serial
    constraint "PK_c61ed680472aa0f58499175d902"
    primary key,
    type          integer   default 0 not null,
    "meetingId"   integer             not null
    constraint "FK_b130d23f4642d1ef51c6e54d257"
    references meeting
    on delete cascade,
    "userId"      integer             not null
    constraint "FK_359c8244808809db5ee96ed066e"
    references "user"
    on delete cascade,
    content       varchar                     ,
    "appliedDate" timestamp           not null,
    status        integer   default 0 not null,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create index if not exists "meetingId_index"
    on apply ("meetingId");

create index if not exists "userId_index"
    on apply ("userId");

-- 동일 사용자의 같은 모임 중복 신청 방지
create unique index if not exists uq_apply_meeting_user
    on apply ("meetingId", "userId");

create table if not exists notice
(
    id                serial
    constraint "PK_705062b14410ff1a04998f86d72"
    primary key
    constraint "UQ_705062b14410ff1a04998f86d72"
    unique,
    title             varchar   not null,
    "subTitle"        varchar   not null,
    contents          varchar   not null,
    "createdDate"     timestamp not null,
    "exposeStartDate" timestamp not null,
    "exposeEndDate"   timestamp not null,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists post
(
    id             serial
    constraint "PK_be5fda3aac270b134ff9c21cdee"
    primary key
    constraint "UQ_be5fda3aac270b134ff9c21cdee"
    unique,
    contents       varchar             not null,
    "createdDate"  timestamp           not null,
    "updatedDate"  timestamp           not null,
    "likeCount"    integer   default 0 not null,
    "userId"       integer             not null
    constraint "FK_5c1cf55c308037b5aca1038a131"
    references "user",
    "meetingId"    integer             not null
    constraint "FK_85e980cf9166f5337c0b2b76bc0"
    references meeting,
    title          varchar             not null,
    "viewCount"    integer   default 0 not null,
    images         text[],
    "commentCount" integer   default 0 not null,
    category       varchar   default 'NORMAL' not null,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists mumu_text
(
    id                 bigserial
    primary key,
    text               varchar(255),
    category           varchar(255),
    show_start_date    timestamp,
    show_end_date      timestamp,
    "createdTimestamp" timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP
);

create table if not exists mumu_post_write_history
(
    id                  serial
    primary key,
    "userId"            integer not null
    constraint fk_mumu_post_write_history_user
    references "user"
    on delete cascade,
    "writtenDate"       date    not null,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_mumu_post_write_history_user_written_date"
    unique ("userId", "writtenDate")
);

create index if not exists "mumu_post_write_history_user_written_date_index"
    on mumu_post_write_history ("userId", "writtenDate");

create table if not exists comment
(
    id            serial
    constraint "PK_0b0e4bbc8415ec426f87f3a88e2"
    primary key
    constraint "UQ_0b0e4bbc8415ec426f87f3a88e2"
    unique,
    contents      varchar             not null,
    depth         integer   default 0 not null,
    "order"       integer   default 0 not null,
    "createdDate" timestamp           not null,
    "updatedDate" timestamp           not null,
    "likeCount"   integer   default 0 not null,
    "userId"      integer
    constraint "FK_c0354a9a009d3bb45a08655ce3b"
    references "user",
    "postId"      integer             not null
    constraint "FK_94a85bb16d24033a2afdd5df060"
    references post
    on delete cascade,
    "parentId"    integer,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists "like"
(
    id            serial
    constraint "PK_eff3e46d24d416b52a7e0ae4159"
    primary key
    constraint "UQ_eff3e46d24d416b52a7e0ae4159"
    unique,
    "createdDate" timestamp not null,
    "userId"      integer   not null
    constraint "FK_e8fb739f08d47955a39850fac23"
    references "user",
    "postId"      integer
    constraint "FK_3acf7c55c319c4000e8056c1279"
    references post
    on delete cascade,
    "commentId"   integer
    constraint "FK_d86e0a3eeecc21faa0da415a18a"
    references comment
    on delete cascade,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists report
(
    id            serial
    constraint "PK_99e4d0bea58cba73c57f935a546"
    primary key
    constraint "UQ_99e4d0bea58cba73c57f935a546"
    unique,
    "createdDate" timestamp not null,
    "commentId"   integer
    constraint "FK_97372830f2390803a3e2df4a46e"
    references comment,
    "userId"      integer   not null
    constraint "FK_e347c56b008c2057c9887e230aa"
    references "user"
    on delete cascade,
    "postId"      integer
    constraint "FK_4b6fe2df37305bc075a4a16d3ea"
    references post
    on delete cascade,
    "meetingDemandId" integer
    constraint fk_report_meeting_demand
    references meeting_demand
    on delete cascade,
    "meetingDemandCommentId" integer
    constraint fk_report_meeting_demand_comment
    references meeting_demand_comment
    on delete cascade,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists advertisement
(
    id                             serial
    primary key,
    "advertisementLink"            varchar(255),
    "advertisementEndDate"         timestamp(6),
    "advertisementStartDate"       timestamp(6),
    priority                       bigint,
    "advertisementCategory"        varchar(255)
    constraint "advertisement_advertisementCategory_check"
    check (("advertisementCategory")::text = ANY
((ARRAY ['POST'::character varying, 'MEETING'::character varying, 'MEETING_TOP'::character varying])::text[])),
    "advertisementDesktopImageUrl" varchar(255),
    "advertisementMobileImageUrl"  varchar(255),
    "calendarImageUrl"             varchar(255),
    "titlePrefix"                  varchar(255),
    "titleHighlight"               varchar(255),
    "titleSuffix"                  varchar(255),
    "subTitle"                     varchar(255),
    "isSponsoredContent"           boolean   default false not null,
    "isDisplay"                    boolean   default true not null,
    "eventType"                    varchar(255)
    constraint "advertisement_eventType_check"
    check (("eventType")::text = ANY
((ARRAY ['SOPKATHON'::character varying, 'NETWORKING'::character varying])::text[])),
	    "targetGeneration"             varchar(255) default 'ALL' not null
	    constraint "advertisement_targetGeneration_check"
	    check (("targetGeneration")::text = ANY
	((ARRAY ['ALL'::character varying, 'ACTIVE'::character varying, 'RECENT'::character varying])::text[])),
	    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
	    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
	    );

-- SoptMap Tables
create table if not exists subway_station
(
    id                 bigserial
    primary key,
    name               varchar(255) not null,
    lines              jsonb        not null,
    latitude           numeric(10, 7),
    longitude          numeric(10, 7),
    "createdTimestamp" timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP
);

create table if not exists sopt_map
(
    id                     bigserial
    primary key,
    place_name             varchar(255) not null,
    description            text,
    map_tags               jsonb,
    nearby_station_ids     jsonb,
    naver_link             varchar(500),
    kakao_link             varchar(500),
    creator_id             bigint       not null,
    good_point             varchar(80),
    bad_point              varchar(80),
    capacity               integer,
    total_price            bigint,
    nights                 integer,
    reservation_link       varchar(1000),
    road_address           varchar(255),
    detail_address         varchar(100),
    kakao_place_name       varchar(100),
    latitude               numeric(10, 7),
    longitude              numeric(10, 7),
    "createdTimestamp"     timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"    timestamp default CURRENT_TIMESTAMP
);

create table if not exists map_recommended
(
    id                 bigserial
    primary key,
    sopt_map_id        bigint  not null,
    user_id            bigint  not null,
    active             boolean not null default true,
    "createdTimestamp" timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP
);

-- Dining Tables
create table if not exists dining_round
(
    id                    serial
    primary key,
    "meetingId"           integer      not null
    constraint fk_dining_round_meeting
    references meeting
    on delete cascade,
    place                 varchar(30),
    "naverMapLink"        varchar(500),
    "kakaoMapLink"        varchar(500),
    "startTime"           time,
    status                varchar      not null default 'OPEN',
    "closedAt"            timestamp,
    "isPlaceModified"     boolean      not null default false,
    "isLinkModified"      boolean      not null default false,
    "isStartTimeModified" boolean      not null default false,
    "createdTimestamp"    timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp"   timestamp default CURRENT_TIMESTAMP
);

create index if not exists "dining_round_meeting_index"
    on dining_round ("meetingId");

create index if not exists "dining_round_open_index"
    on dining_round (status) where status = 'OPEN';

create table if not exists dining_attendance
(
    id                  serial
    primary key,
    "roundId"           integer   not null
    constraint fk_dining_attendance_round
    references dining_round
    on delete cascade,
    "userId"            integer   not null
    constraint fk_dining_attendance_user
    references "user"
    on delete cascade,
    "payerStatus"       varchar,
    "payerRequestedAt"  timestamp,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP,
    constraint "UQ_dining_attendance_round_user"
    unique ("roundId", "userId")
);

create index if not exists "dining_attendance_user_index"
    on dining_attendance ("userId");

create table if not exists dining_deletion_history
(
    id                  serial
    primary key,
    "meetingId"         integer   not null,
    "targetType"        varchar   not null,
    "targetId"          integer   not null,
    "deletedByUserId"   integer   not null,
    snapshot            jsonb     not null,
    "createdTimestamp"  timestamp default CURRENT_TIMESTAMP,
    "modifiedTimestamp" timestamp default CURRENT_TIMESTAMP
);

create index if not exists "dining_deletion_history_meeting_index"
    on dining_deletion_history ("meetingId");
