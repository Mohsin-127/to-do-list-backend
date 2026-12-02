-- Align the description column with the JPA mapping (varchar(2000)).
alter table todos
    alter column description type varchar(2000);
