# DonSang — Réseau de don de sang (mini-projet SOA, LSI3 — FSS)

Application orientée services pour la gestion d'un réseau de don de sang :
donneurs, centres de collecte, dons, demandes urgentes des hôpitaux et stocks par groupe sanguin.

| Technologie | Rôle dans le projet |
|---|---|
| **XML / XSD / XPath** (JAXP) | Export du réseau en XML, schéma de validation, requêtes XPath |
| **SOAP** (Jakarta XML Web Services + JAXB) | Règles métier sous contrat WSDL : éligibilité, compatibilité, prochaine date de don, attestation |
| **REST** (JAX-RS / Jersey 3, Tomcat 10) | CRUD des ressources en JSON : donneurs, centres, dons, demandes, stocks |
| **MySQL** (JPA / Hibernate 6) | Persistance |
| **JavaFX** | Interface graphique qui consomme les deux services |

## Architecture

```
                    ┌──────────────── Client JavaFX (donsang-client) ────────────────┐
                    │  Proxy SOAP généré par wsimport        RestClient (HttpClient)  │
                    └──────────┬───────────────────────────────────────┬─────────────┘
                     SOAP / HTTP (XML)                         HTTP + JSON
                               │                                       │
          ┌────────────────────▼───────────┐          ┌────────────────▼────────────────┐
          │ donsang-soap  (port 8081)      │          │ donsang-rest (Tomcat 10, 8080)  │
          │ Endpoint.publish + JAXB        │          │ Jersey : /api/donneurs, ...     │
          └────────────────────┬───────────┘          └────────────────┬────────────────┘
                               └─────────────┬─────────────────────────┘
                                ┌────────────▼─────────────┐
                                │ donsang-core             │  couche métier (règles, validation)
                                │ model / dao / metier     │  + accès aux données (JPA)
                                └────────────┬─────────────┘
                                         MySQL (donsang)

   donsang-xml : reseau-don-sang.xml + .xsd, validation et requêtes XPath (indépendant)
```

| Module | Contenu |
|---|---|
| `donsang-core` | Entités JPA (`model`), DAO (`dao`), règles métier et validation (`metier`) — partagé par SOAP et REST |
| `donsang-xml` | `reseau-don-sang.xml`, `reseau-don-sang.xsd`, un XML invalide de démonstration, `MainXml` |
| `donsang-soap` | `IServiceDonSang` (contrat), `ServiceDonSang` (implémentation), DTO JAXB, `DonSangFault`, `ServeurJWS` |
| `donsang-rest` | `RestApplication`, ressources JAX-RS, DTO JSON, `ExceptionMapper` (codes HTTP) → `donsang.war` |
| `donsang-client` | Interface JavaFX ; proxy SOAP généré depuis `src/main/resources/wsdl/ServiceDonSang.wsdl` |
| `database` | `donsang.sql` : création de la base, de l'utilisateur et jeu de données de test |

## Prérequis

- JDK 17 ou plus (testé avec JDK 21)
- Maven 3.9 (celui d'IntelliJ convient)
- MySQL 8
- Tomcat **10.1** (Jakarta EE 10) — *Tomcat 9 ne convient pas* (il utilise `javax.*`). Optionnel : voir `jetty:run` ci-dessous.
- SoapUI et Postman pour les tests

## Installation et lancement

> **Lancement rapide (Windows)** : une fois la base créée (étape 1), double-cliquez sur `DonSang.bat`.
> Il démarre le service SOAP et l'API REST dans leurs propres fenêtres, attend qu'ils répondent,
> puis ouvre l'interface JavaFX. Les chemins du JDK et de Maven sont en tête de `lancer-donsang.ps1`.

### 1. Base de données

```bash
mysql -u root -p < database/donsang.sql
```

Le script crée la base `donsang`, l'utilisateur `donsang` / `donsang` et les données de test.
Pour utiliser un autre compte, modifiez `donsang-core/src/main/resources/db.properties`
(ou passez `-Ddonsang.db.user=... -Ddonsang.db.password=...`).

### 2. Compilation

```bash
mvn clean install
```

### 3. Partie XML (A1)

```bash
mvn -pl donsang-xml exec:java
```

Valide le XML (valide puis invalide) contre le XSD et exécute 12 requêtes XPath.

### 4. Service SOAP (A3)

```bash
mvn -pl donsang-soap exec:java
```

- WSDL : <http://localhost:8081/donsang/ServiceDonSang?wsdl>
- XSD généré : <http://localhost:8081/donsang/ServiceDonSang?xsd=1>

Opérations : `verifierEligibilite`, `verifierCompatibilite`, `trouverDonneursCompatibles`,
`calculerProchaineDateDon`, `genererAttestationDon`. Les erreurs sont renvoyées en **SOAP Fault**
(`DonSangFault` avec un `faultInfo` : `INTROUVABLE`, `DONNEES_INVALIDES`, `CONFLIT`, `ERREUR_TECHNIQUE`).

### 5. API REST (B1/B2)

**Avec Tomcat 10** : copier `donsang-rest/target/donsang.war` dans `tomcat/webapps/`, démarrer Tomcat.

**Sans Tomcat (développement)** :

```bash
mvn -pl donsang-rest jetty:run
```

Base : <http://localhost:8080/donsang/api>

| Verbe | URI | Codes |
|---|---|---|
| GET | `/donneurs?groupe=O-&ville=Sfax&cin=…` | 200 |
| GET | `/donneurs/{id}` · `/donneurs/{id}/dons` | 200, 404 |
| POST | `/donneurs` | 201 (+ `Location`), 400, 409 (CIN existant) |
| PUT | `/donneurs/{id}` | 200, 400, 404, 409 |
| DELETE | `/donneurs/{id}` | 204, 404, 409 (donneur ayant des dons) |
| GET/POST/PUT/DELETE | `/centres`, `/centres/{id}` | idem |
| GET/POST/PUT/DELETE | `/dons?donneurId=&centreId=&type=`, `/dons/{id}` | POST/PUT → 409 si donneur non éligible |
| GET/POST/PUT/DELETE | `/demandes?statut=&groupe=`, `/demandes/{id}` | idem |
| PATCH | `/demandes/{id}/statut` `{"statut":"SATISFAITE"}` | 200, 400, 404, 409 |
| GET | `/stocks` | 200 |

> Dans une URL, `+` signifie espace : écrire `groupe=A%2B` (l'API accepte aussi `A ` par tolérance).

Toutes les erreurs ont le même format JSON :
```json
{ "status": 409, "erreur": "Conflict", "message": "...", "details": ["..."], "chemin": "/dons", "horodatage": "..." }
```

### 6. Interface JavaFX (B3)

Démarrer d'abord SOAP et REST, puis :

```bash
mvn -pl donsang-client javafx:run
```

Onglets : Tableau de bord, Donneurs, Dons, Demandes urgentes, Stocks, Centres, Vérifications.
Les boutons bleus appellent le service SOAP, les autres l'API REST. Les erreurs (codes HTTP ou SOAP Fault)
s'affichent dans une boîte de dialogue avec leurs détails.

Pour régénérer le proxy SOAP après une modification du contrat : relancer le service, télécharger
`?wsdl` et `?xsd=1` dans `donsang-client/src/main/resources/wsdl/` (en remplaçant le `schemaLocation`
par `ServiceDonSang_schema1.xsd`), puis `mvn -pl donsang-client generate-sources`.

## Règles métier (configurables dans `ReglesDon` et `Enums.TypeDon`)

- Âge 18–65 ans, poids ≥ 50 kg
- Délai minimal entre deux dons du même type : sang total 56 j, plasma 14 j, plaquettes 28 j
- Sang total : 6 dons / 12 mois (homme), 4 (femme)
- Conservation : sang total 42 j, plasma 1 an, plaquettes 5 j (sert au calcul des stocks)
- Compatibilité ABO / Rhésus des globules rouges

*Valeurs indicatives inspirées des recommandations usuelles, à confirmer auprès du CNTS.*

## Données de test utiles

| CIN | Donneur | Situation |
|---|---|---|
| 08765432 | Mariem Ben Salah (A+) | éligible |
| 01098765 | Walid Frikha (O-) | éligible, donneur universel |
| 09876543 | Amine Trabelsi (O-) | non éligible : don il y a 20 jours |
| 03210987 | Karim Masmoudi | non éligible : plus de 65 ans (refus définitif) |
| 04321098 | Ines Chaabane | non éligible : poids 48 kg |
