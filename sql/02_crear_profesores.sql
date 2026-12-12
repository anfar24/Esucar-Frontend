-- Ejecutar en el SQL Editor de Supabase antes de reiniciar el backend.
-- Requiere que public.usuarios ya exista.
create table public.profesores (
    usuario_id bigint primary key references public.usuarios(id) on delete cascade,
    especialidad_principal varchar(100) not null,
    especialidad_secundaria varchar(100) not null,
    especialidad_terciaria varchar(100) not null,
    cupos_disponibles integer not null check (cupos_disponibles >= 0)
);

alter table public.profesores enable row level security;
