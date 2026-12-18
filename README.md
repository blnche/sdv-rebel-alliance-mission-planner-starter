# Rebel Alliance Mission Planner · Starter

Projet réalisé par **RICHIR Marie** et **PELTIER Blanche** dans le cadre du module JAVA M1 SUP de Vinci.

## Technologies

- Java 25
- Spring Boot 4.2
- Maven (wrapper fourni)

## Lancer

Depuis IntelliJ IDEA (classe `RebelAllianceMissionPlannerApplication`), ou en ligne de commande :

```bash
mvnw.cmd spring-boot:run
mvnw.cmd clean test
```

## Ce que le starter fournit

Le **catalogue écrit en dur** du jour 1, réparti selon les couches vues en cours :

| Type (`model`) | Contrat (`repository`) | Implémentation en dur (`repository`) |
|---|---|---|
| `Vaisseau` (id, nom, capacité de passagers) | `VaisseauRepository` | `VaisseauRepositoryInMemory` |
| `Planete` (id, nom) | `PlaneteRepository` | `PlaneteRepositoryInMemory` |
| `Personnage` (id, nom) | `PersonnageRepository` | `PersonnageRepositoryInMemory` |

Les identifiants sont ceux de [SWAPI](https://swapi.dev). Les implémentations sont des beans Spring (`@Repository`) : il suffit de demander le contrat dans un constructeur.

> Les noms des classes, des attributs, des méthodes et des packages **ne sont pas imposés** : renommez, déplacez, complétez librement.

Tout le reste (missions, règles métier, API, persistance, client SWAPI) est à écrire.

## API REST

L'application tourne sur le port **8081**.

### Routes

| Méthode | URL | Description | Réponse |
|---|---|---|---|
| GET | `/api/ships` | Liste tous les vaisseaux | 200 |
| GET | `/api/planets` | Liste toutes les planètes | 200 |
| GET | `/api/passengers` | Liste tous les personnages | 200 |
| GET | `/api/missions` | Liste toutes les missions | 200 |
| GET | `/api/missions/{id}` | Détail d'une mission | 200 |
| POST | `/api/missions` | Crée une mission | 201 + header `Location` |
| POST | `/api/missions/{id}/complete` | Termine une mission | 200 |

### Exemples

**Lister les vaisseaux**
```bash
curl http://localhost:8081/api/ships
```

**Lister les planètes**
```bash
curl http://localhost:8081/api/planets
```

**Lister les personnages**
```bash
curl http://localhost:8081/api/passengers
```

**Lister les missions**
```bash
curl http://localhost:8081/api/missions
```

**Détail d'une mission**
```bash
curl http://localhost:8081/api/missions/1
```

**Créer une mission**
```bash
curl -X POST http://localhost:8081/api/missions \
  -H "Content-Type: application/json" \
  -d '{
    "missionName": "Operation Alderaan",
    "shipId": 2,
    "planetId": 1,
    "crewIds": [1, 2]
  }'
```

Réponse : `201 Created` avec le header `Location: /api/missions/1`

**Terminer une mission**
```bash
curl -X POST http://localhost:8081/api/missions/1/complete
```

Réponse : `200 OK` avec la mission mise à jour (statut `COMPLETED`)

## Persistance

Tous les paramètres sont dans `application.yml` :

```yaml
app:
  missions:
    storage: file          # "file" → fichier JSON | "memory" → en mémoire (défaut)
    file: data/missions.json  # chemin du fichier (si storage: file)
  catalog:
    source: swapi          # "swapi" → API SWAPI | "memory" → catalogue en dur (défaut)
  swapi:
    url: https://swapi.dev/api  # adresse de SWAPI
```

Le fichier `data/missions.json` est créé automatiquement à la première écriture. Il n'est pas versionné.

### Format du fichier JSON

```json
{
  "missions": [
    {
      "id": 1,
      "name": "Operation Tatooine",
      "planet": { "id": 1, "nom": "Tatooine" },
      "ship": { "id": 10, "nom": "Millennium Falcon", "capacitePassagers": 6 },
      "crew": [
        { "id": 1, "nom": "Luke Skywalker" }
      ],
      "status": "PLANNED"
    }
  ]
}
```
