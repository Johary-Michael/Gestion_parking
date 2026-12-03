# Système de Gestion d'un Parking Intelligent (Smart Parking System)
Projet Spring Boot 3 / Java 21 / Maven / MySQL / Thymeleaf / Bootstrap 5 / Spring Security (RBAC)

Ce projet implémente l'intégralité d'un système de gestion de parking intelligent de production, interconnectant base de données relationnelle MySQL, API REST sécurisée, contrôle d'accès strict par rôles (RBAC) et interfaces web Thymeleaf.

---

## 1. Matrice de Contrôle d'Accès par Rôles (RBAC)

L'application applique un cloisonnement strict des privilèges au niveau Web (URL et templates Thymeleaf avec `sec:authorize`) et au niveau méthode (`@PreAuthorize`) :

| Fonctionnalité / Endpoint | ROLE_ADMIN | ROLE_MANAGER | ROLE_OPERATOR | ROLE_USER |
|---|:---:|:---:|:---:|:---:|
| **Tableau de bord financier & global** (`/dashboard`, `/`) | ✅ Accès total | ✅ Accès total | ❌ Refusé (403) | ❌ Refusé (403) |
| **Chiffre d'affaires & Revenus** (`/api/parking/revenue`) | ✅ Accès total | ✅ Accès total | ❌ Refusé (403) | ❌ Refusé (403) |
| **Plan 2D interactif** (`/parking/map`) | ✅ Avec actions | ✅ Avec actions | ✅ Avec actions | 👁️ Consultation & Réservation |
| **Changer le statut d'une place** (Libre, Hors-service) | ✅ Oui | ✅ Oui | ✅ Oui | ❌ Refusé (403) |
| **Créer / Supprimer une place** (`/spaces/create`, `/spaces/*/delete`) | ✅ Oui | ❌ Non | ❌ Non | ❌ Non |
| **Administration des places** (`/spaces`) | ✅ CRUD total | 👁️ Consultation | ❌ Refusé (403) | ❌ Refusé (403) |
| **Gestion des passages barrière** (`/records/entry`, `/records/exit`) | ✅ Oui | 👁️ Consultation | ✅ Opérateur actif | ❌ Refusé (403) |
| **Historique des mouvements** (`/records`) | ✅ Oui | ✅ Oui | ✅ Oui | ❌ Refusé (403) |
| **Réservations** (`/reservations`) | ✅ Toutes | ✅ Toutes | 👁️ Toutes | 🔒 Ses propres réservations |
| **Abonnements** (`/reservations/subscriptions`) | ✅ Gestion | ✅ Gestion | 👁️ Consultation | 🔒 Ses propres abonnements |
| **Gestion des comptes utilisateurs** (`/api/users/**`) | ✅ Oui | ❌ Refusé (403) | ❌ Refusé (403) | ❌ Refusé (403) |

---

## 2. Redirection Intelligente à la Connexion

Le gestionnaire de succès d'authentification (`CustomAuthenticationSuccessHandler`) redirige chaque profil vers son environnement de travail :
- **`ROLE_ADMIN` & `ROLE_MANAGER`** $\rightarrow$ `/dashboard` (KPI, métriques et supervision globale)
- **`ROLE_OPERATOR`** $\rightarrow$ `/records` (Poste opérationnel de barrière d'entrée/sortie)
- **`ROLE_USER`** $\rightarrow$ `/reservations` (Espace client personnel pour réserver des places)

En cas de tentative d'accès non autorisé, la page élégante `/access-denied` (HTTP 403) informe l'utilisateur et lui propose un bouton de retour vers son espace habilité.

---

## 3. Comptes de Test (Mot de passe : `password123`)

| Profil | Email | Mot de passe | Rôle | Page d'atterrissage |
|---|---|---|---|---|
| **Administrateur** | `admin@parking.com` | `password123` | `ROLE_ADMIN` | `/dashboard` |
| **Gestionnaire** | `manager@parking.com` | `password123` | `ROLE_MANAGER` | `/dashboard` |
| **Opérateur** | `operator@parking.com` | `password123` | `ROLE_OPERATOR` | `/records` |
| **Usager / Client** | `jean.dupont@gmail.com` | `password123` | `ROLE_USER` | `/reservations` |

---

## 4. Endpoints REST Principaux (`/api`)

| Méthode | URL | Rôles Autorisés | Description |
|---|---|:---:|---|
| `POST` | `/api/parking/spaces` | `ADMIN` | Création d'une place de parking |
| `DELETE` | `/api/parking/spaces/{id}` | `ADMIN` | Suppression d'une place |
| `PATCH` | `/api/parking/spaces/{id}/status` | `ADMIN`, `MANAGER`, `OPERATOR` | Changement de statut de place |
| `GET` | `/api/parking/spaces/available` | `ADMIN`, `MANAGER`, `OPERATOR`, `USER` | Consultation des places disponibles |
| `POST` | `/api/parking/entries` | `ADMIN`, `OPERATOR` | Enregistrement d'une entrée de véhicule |
| `POST` | `/api/parking/exits` | `ADMIN`, `OPERATOR` | Validation sortie & calcul de la facture |
| `GET` | `/api/parking/occupancy` | `ADMIN`, `MANAGER`, `OPERATOR`, `USER` | Statistiques du taux d'occupation |
| `GET` | `/api/parking/revenue` | `ADMIN`, `MANAGER` | Chiffre d'affaires et statistiques financières |
| `POST` | `/api/reservations` | `ADMIN`, `MANAGER`, `USER` | Création d'une réservation |
| `POST` | `/api/subscriptions` | `ADMIN`, `MANAGER`, `USER` | Souscription d'un abonnement |
| `POST` | `/api/users` | `ADMIN` | Création d'utilisateurs |

---

## 5. Lancement du Projet

1. S'assurer que le service MySQL local est démarré sur le port `3306` (Base : `smart_parking_db`).
2. Exécuter :
```bash
./mvnw spring-boot:run
```
3. Ouvrir votre navigateur sur :
`http://localhost:8080/login`
