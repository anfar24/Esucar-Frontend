-- Ejecutar una sola vez en Supabase, después de crear usuarios y profesores.
create table public.asignaciones (
    alumno_id bigint primary key references public.usuarios(id),
    profesor_id bigint not null references public.profesores(usuario_id),
    tema varchar(100) not null
);

create index asignaciones_profesor_idx on public.asignaciones(profesor_id);
alter table public.asignaciones enable row level security;
