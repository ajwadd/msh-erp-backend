# Morocco Smart Hospitality (MSH) — Backend

Monolithe Modulaire **Spring Boot 3.3 (Java 17)** conçu selon les principes **DDD (Domain-Driven Design)** et **Architecture Hexagonale** pour la plateforme SaaS ERP & PMS dédiée à l'hôtellerie marocaine.

## Modules
- `shared` : Kernel partagé (`TenantContext`, RFC 7807 `GlobalExceptionHandler`)
- `identity` : Authentification JWT, Multi-Tenancy & Rôles
- `property` : Gestion des propriétés, types de chambres et chambres
- `booking` : Moteur de réservation & anti-double réservation PostgreSQL (`btree_gist`)
- `guest` : CRM Clients (conformité CNDP & détection de doublons)
- `workforce` : Gestion des tâches opérationnelles (ménage, maintenance)
- `billing` : Facturation fiscale marocaine (TVA, taxe de séjour) & paiements idempotents
- `analytics` : Indicateurs clés (KPIs, taux d'occupation, chiffre d'affaires)

## Démarrage rapide
```bash
docker compose -f infra/docker-compose.yml up -d
./mvnw spring-boot:run
```
