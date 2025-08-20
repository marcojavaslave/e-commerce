set search_path to blog;

select * from post;

select * from 
	profile.user_profile up join auth.users u
	on up.user_id = u.id;