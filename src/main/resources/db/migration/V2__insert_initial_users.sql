insert into users.user (nome, cpf, endereco, email, telefone, data_cadastro)
select 'marcela', '123', 'Rua abc', 'marcela@email.com', '1234-3454', timestamp '2019-11-17 21:04:51.701'
where not exists (
    select 1 from users.user where email = 'marcela@email.com'
);

insert into users.user (nome, cpf, endereco, email, telefone, data_cadastro)
select 'marcelo', '123', 'Rua abc', 'marcelo@email.com', '1234-3454', timestamp '2019-11-17 21:04:51.701'
where not exists (
    select 1 from users.user where email = 'marcelo@email.com'
);
