
create schema if not exists is_ontology;

create table is_ontology.ontology_entity (
                                 id bigserial primary key,
                                 uri text not null unique,
                                 code text not null unique,
                                 label text not null,
                                 entity_type text not null, -- class, property, individual, datatype, vocabulary
                                  parent_id bigint null references is_ontology.ontology_entity(id),
                                 status text not null default 'active', -- active, deprecated, draft
                                 description text null,
                                 json_doc jsonb not null default '{}'::jsonb,
                                 created_at timestamp not null default now(),
                                 updated_at timestamp not null default now()
);


create table is_ontology.ontology_relation (
                                   id bigserial primary key,
                                    subject_id bigint not null references is_ontology.ontology_entity(id),
                                    predicate_id bigint not null references is_ontology.ontology_entity(id),
                                    object_id bigint null references is_ontology.ontology_entity(id),
                                   object_literal text null,
                                   object_json jsonb null,
                                   language_code text null,
                                   valid_from timestamp null,
                                   valid_to timestamp null,
                                   source text null,
                                   confidence numeric(5,4) null,
                                   status text not null default 'active',
                                   created_at timestamp not null default now(),
                                   updated_at timestamp not null default now(),
                                   constraint chk_relation_object check (
                                       (object_id is not null)::int +
                                       (object_literal is not null)::int +
                                       (object_json is not null)::int = 1
)
    );

create table is_ontology.ontology_version (
                                  id bigserial primary key,
                                  version_code text not null unique,
                                  label text null,
                                  description text null,
                                  released_at timestamp null,
                                  is_current boolean not null default false,
                                  metadata jsonb not null default '{}'::jsonb
);

create table is_ontology.ontology_schema (
                                 id bigserial primary key,
                                 code text not null unique,
                                 label text not null,
                                 description text null,
                                 metadata jsonb not null default '{}'::jsonb
);

create table is_ontology.rdf_triple (
                            id bigserial primary key,
                            subject_uri text not null,
                            predicate_uri text not null,
                            object_uri text null,
                            object_literal text null,
                            datatype_uri text null,
                            lang text null,
                            metadata jsonb not null default '{}'::jsonb
);

create index idx_ontology_entity_type on is_ontology.ontology_entity(entity_type);
create index idx_ontology_entity_parent on is_ontology.ontology_entity(parent_id);
create index idx_ontology_entity_jsonb on is_ontology.ontology_entity using gin(json_doc);

create index idx_ontology_relation_subject on is_ontology.ontology_relation(subject_id);
create index idx_ontology_relation_predicate on is_ontology.ontology_relation(predicate_id);
create index idx_ontology_relation_object on is_ontology.ontology_relation(object_id);
create index idx_ontology_relation_jsonb on is_ontology.ontology_relation using gin(object_json);

create table is_ontology.ontology_diagram (
    id          bigserial primary key,
    name        text not null,
    description text null,
    canvas_json jsonb not null default '{}'::jsonb,
    created_at  timestamp not null default now(),
    updated_at  timestamp not null default now()
);
