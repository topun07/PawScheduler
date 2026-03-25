-- CUSTOMERS
create table if not exists customers (
                                         id          varchar(64) primary key,
    first_name  varchar(80)  not null,
    last_name   varchar(80)  not null,
    email       varchar(255) not null,
    phone       varchar(32),
    first_time  boolean      not null
    );

-- GROOMERS
create table if not exists groomers (
                                        id                 varchar(64) primary key,
    name               varchar(120) not null,
    max_concurrent     int          not null,
    break_between_min  int          not null
    );

-- PETS
create table if not exists pets (
                                    id                         varchar(64) primary key,
    customer_id                varchar(64)  not null,
    name                       varchar(120) not null,
    species                    varchar(32),
    breed                      varchar(120),
    size                       varchar(8),        -- keep "size" to match your data-dev.sql
    weight_lbs                 double,
    coat_type                  varchar(64),
    last_grooming_appointment_id varchar(64)
    );

-- VACCINE RECORDS
create table if not exists vaccine_records (
                                               id          varchar(64) primary key,
    pet_id      varchar(64)  not null,
    vaccine     varchar(64)  not null,
    date_given  date         not null,
    valid_until date,
    source      varchar(64)
    );

create table if not exists grooming_appointments (
                                                     id varchar(64) primary key,
    pet_id varchar(64) not null,
    customer_id varchar(64) not null,
    groomer_id varchar(64) not null,
    start_time timestamp not null,
    end_time   timestamp not null,
    service varchar(64) not null,
    status varchar(32) not null,
    duration_min int not null,
    sizing_note varchar(1000)
    );

create index if not exists ix_ga_groomer_start on grooming_appointments (groomer_id, start_time);
create index if not exists ix_vax_pet on vaccine_records (pet_id);
create index if not exists ix_pet_customer on pets (customer_id);
create index if not exists ix_appt_customer_end on grooming_appointments (customer_id, end_time);

-- audit/status fields for appointments
alter table grooming_appointments add column if not exists completed_at timestamp;
alter table grooming_appointments add column if not exists canceled_at timestamp;
alter table grooming_appointments add column if not exists cancel_reason varchar(200);

alter table groomers add column if not exists work_start_hour int;  -- 0..23
alter table groomers add column if not exists work_end_hour   int;  -- 0..23

create index if not exists ix_ga_overlap on grooming_appointments (groomer_id, start_time, end_time);

create table if not exists appointment_status_history (
                                                          id             varchar(64) primary key,
    appointment_id varchar(64) not null,
    status         varchar(32) not null,
    note           varchar(200),
    changed_at     timestamp    not null
    );

create index if not exists ix_hist_appt_time on appointment_status_history (appointment_id, changed_at);
