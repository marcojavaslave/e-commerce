 create schema auth;
 set search_path to auth;
 
 create table users (
 	id bigserial primary key,
 	username varchar unique not null,
 	email varchar unique,
 	password varchar not null,
 	enabled boolean default true,
 	created_at timestamp default CURRENT_TIMESTAMP
 );
 
 create table roles (
 	id bigserial primary key,
 	name varchar unique not null
 );
 
 create table user_roles (
 	id bigserial primary key,
 	user_id bigint not null,
 	role_id bigint not null,
 	foreign key (user_id) references users(id) on delete CASCADE,
 	foreign key (role_id) references roles(id) on delete CASCADE
 );
 
 insert into roles (name) values
	('USER'),
	('ADMIN');