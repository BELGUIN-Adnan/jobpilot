DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS companies;

create table companies(
id integer generated always as identity primary key,
name text not null check (length(trim(name)) > 0)
);
CREATE UNIQUE INDEX companies_name_lower_idx ON companies (LOWER(name));
create table applications(
id integer generated always as identity primary key,
company_id integer not null references companies(id),
title text not null check (length(trim(title)) > 0),
city text not null,
status text not null default 'APPLIED'
check (status in ('APPLIED', 'INTERVIEW', 'OFFER', 'REJECTED')),
salary integer not null check (salary>=0)
);
CREATE UNIQUE INDEX offer_cant_exist_twice ON applications (company_id, LOWER(title), LOWER(city));