create table users
(
    id          bigint primary key generated always as identity,
    name        varchar(50),
    email       varchar(50),
    age         smallint check (age > 0),
    created_at  timestamp
);

insert into users (name, email, age)
values ('Alex', 'alex@alex.com', 20),
       ('Rose', 'rose@rose.com', 35);