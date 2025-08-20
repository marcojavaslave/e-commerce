create schema blog;

set search_path to blog;

create table category (
	id bigserial primary key,
	name varchar not null
);

create table post (
	id bigserial primary key,
	user_profile_id bigint not null,
	category_id bigint not null,
	title varchar not null,
	body text not null,
	status varchar not null,
	slug varchar,
	created_at timestamp default current_timestamp,
	updated_at timestamp,
	foreign key (user_profile_id) references profile.user_profile(id),
	foreign key (category_id) references category(id)
);

create table comment (
	id bigserial primary key,
	user_profile_id bigint not null,
	post_id bigint not null,
	comment_text text not null,
	foreign key (user_profile_id) references profile.user_profile(id),
	foreign key (post_id) references post(id)
);
-- not yet implemented
create table post_like (
	id bigserial primary key,
	user_profile_id bigint not null,
	post_id bigint not null,
	type int not null,
	foreign key (user_profile_id) references profile.user_profile(id),
	foreign key (post_id) references post(id)
);

-- not yet implemented on BE
create table tag (
	id bigserial primary key,
	name varchar not null
);
-- not yet implemented on BE
create table post_tag (
	id bigserial primary key,
	post_id bigint not null,
	tag_id bigint not null,
	foreign key (post_id) references post(id),
	foreign key (tag_id) references tag(id)
);
