create table todo_lists (
  id uuid primary key,
  title varchar(160) not null,
  created_at timestamptz not null default now()
);

create table todos (
  id uuid primary key,
  todo_list_id uuid not null references todo_lists(id) on delete cascade,
  title varchar(240) not null,
  completed boolean not null default false,
  due_date date,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index idx_todos_list_created_at on todos(todo_list_id, created_at desc);

insert into todo_lists (id, title)
values ('00000000-0000-0000-0000-000000000001', 'Inbox');
