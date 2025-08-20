set search_path to auth;

insert into roles (name) values
	('USER'),
	('ADMIN');

select * from roles;

select * from users;

select * from user_roles;

delete from users where id = 1;