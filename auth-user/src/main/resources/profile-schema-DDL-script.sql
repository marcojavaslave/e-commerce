create schema profile;

set search_path to profile;

create table user_profile (
	id bigserial primary key,
	user_id bigint not null,
	first_name varchar not null,
	last_name varchar not null,
	bio text,
	avatar_url varchar,
	location varchar,
	birthdate date,
	website varchar,
	foreign key (user_id) references auth.users(id)
);