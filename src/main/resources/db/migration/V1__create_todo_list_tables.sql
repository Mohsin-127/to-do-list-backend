-- =====================================================================
-- V1: initial schema for the to-do-list application
-- =====================================================================

-- Application users (authentication is handled by Spring Security)
create table users (
    id         bigserial primary key,
    username   varchar(50)  not null,
    email      varchar(255) not null,
    password   varchar(255) not null,
    created_at timestamptz  not null default now(),
    updated_at timestamptz  not null default now(),
    constraint uq_users_username unique (username),
    constraint uq_users_email unique (email)
);

-- To-do items, each owned by a user
create table todos (
    id          bigserial primary key,
    title       varchar(255) not null,
    description text,
    completed   boolean      not null default false,
    priority    varchar(10)  not null default 'MEDIUM',
    due_date    timestamptz,
    user_id     bigint       not null,
    created_at  timestamptz  not null default now(),
    updated_at  timestamptz  not null default now(),
    constraint fk_todos_user foreign key (user_id) references users (id) on delete cascade,
    constraint ck_todos_priority check (priority in ('LOW', 'MEDIUM', 'HIGH'))
);

create index idx_todos_user_id  on todos (user_id);
create index idx_todos_completed on todos (completed);
create index idx_todos_due_date  on todos (due_date);

-- Keep updated_at current on every update
create or replace function set_updated_at()
returns trigger as $$
begin
    new.updated_at = now();
    return new;
end;
$$ language plpgsql;

create trigger trg_users_updated_at
    before update on users
    for each row execute function set_updated_at();

create trigger trg_todos_updated_at
    before update on todos
    for each row execute function set_updated_at();
