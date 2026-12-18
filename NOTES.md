1. Où vit chaque règle ? R2 ne concerne qu'une mission ; R3 dépend de toutes les missions. Cela change-t-il l'endroit où on la vérifie ? 
- R2 (capacité du vaisseau) ne regarde que les données de la mission qu'on est en train de créer : le vaisseau et la taille de l'équipage. On peut la vérifier directement dans le service, sans avoir besoin d'aller chercher autre chose.
- R3 (vaisseau déjà engagé) c'est différent, parce qu'elle dépend de toutes les missions qui existent déjà. Il faut donc interroger le repository pour savoir si le vaisseau est libre. Du coup les deux règles vivent dans le service, mais R3 nécessite un appel au stockage là où R2 n'en a pas besoin.


2. Qui génère l'identifiant d'une mission, et pourquoi à cet endroit ?
- C'est le service qui génère l'id, juste avant de construire la mission (méthode nextId()). Comme Mission est un record, son id doit être connu au moment de sa création : il est donc calculé avant le save().
- L'id vaut le plus grand id des missions déjà stockées + 1. Il est calculé à partir de ce que contient le repository, et non avec un compteur en mémoire : au jour 3, quand les missions seront relues depuis un fichier au redémarrage, on ne risque pas de redonner un id déjà utilisé.
- Le service passe par le contrat MissionRepository (findAll()), il ne dépend donc pas de la façon dont les missions sont stockées.


3. Votre liste de missions est-elle un tableau JSON nu ou un objet qui la contient ? Que se passerait-il si vous deviez ajouter un total ou une pagination ?
- La liste de missions est un objet qui contient la liste, par exemple `{"missions": [...]}` plutôt qu'un tableau nu `[...]`.
- Si on devait ajouter un total ou une pagination, avec un tableau nu il faudrait casser le contrat de l'API (changer la structure de la réponse), ce qui briserait les clients existants. Avec un objet enveloppant, on peut simplement ajouter des champs (`"total": 10`, `"page": 1`) sans toucher à la clé `"missions"` : les clients existants continuent de fonctionner.


4. Pourquoi 409 pour un vaisseau déjà engagé, et 422 pour un équipage trop nombreux ?
- 409 (Conflict) : la requête est techniquement valide, mais elle entre en conflit avec l'état actuel du système. Le vaisseau existe, les données sont correctes, mais il est déjà engagé sur une autre mission. C'est un problème de cohérence avec l'état existant, pas un problème avec la requête elle-même.
- 422 (Unprocessable Entity) : la requête est bien formée mais viole une règle métier sur les données envoyées. L'équipage est trop nombreux pour ce vaisseau : c'est la valeur fournie par le client qui est en cause, pas l'état du système.

5. Pourquoi une action « terminer » plutôt qu'une modification du statut par le client ?
- Si on laissait le client modifier le statut librement, il pourrait mettre n'importe quelle valeur, par exemple repasser une mission terminée en cours. On ne veut pas ça.
- Avec une action dédiée, c'est le serveur qui décide si c'est possible ou non. Il vérifie, il libère le vaisseau, et il refuse si ce n'est pas autorisé. Le client dit juste "je veux terminer cette mission", pas "je change le statut à COMPLETED".


6. Trois caractéristiques des données qui posent problème pour votre modèle.
- L'id n'est pas dans le JSON mais dans l'URL de chaque vaisseau (ex: `.../starships/10/`). On l'extrait en parsant la fin de l'URL dans la méthode `extractId()`.
- Les capacités passagers sont des strings avec virgules ("843,342") plutôt que des entiers. On les parse avec `Integer.parseInt(s.passengers().replace(",", ""))`.
- Certaines valeurs valent "unknown" ou "n/a" (par exemple pour des vaisseaux sans passagers connus). `parseInt` lève une `NumberFormatException` dans ce cas, ce qu'on attrape pour retourner un `Optional.empty()` et ignorer ces vaisseaux.


7. Où avez-vous placé la conversion des données SWAPI vers votre modèle ? Avez-vous des objets distincts pour la réponse SWAPI et pour votre modèle ? Qu'est-ce qui changerait si demain les vaisseaux venaient d'un fichier local ?
- La conversion est placée dans la couche repository, dans le package `repository/swapi` créé exprès. C'est le repository qui connaît SWAPI, pas le service.
- Oui, on a des objets distincts : `SwapiStarship` et `SwapiResponse` représentent ce que SWAPI renvoie, et `Vaisseau` est le modèle métier de l'application. La conversion entre les deux se fait dans la méthode `toShip()` du `SwapiShipRepository`.
- Si demain les vaisseaux venaient d'un fichier local, on créerait un nouveau repository qui implémente `VaisseauRepository` et lit le fichier. Le service et les controllers ne changeraient pas du tout : ils parlent à l'interface, pas à l'implémentation. On changerait juste la propriété `app.catalog.source` dans l'`application.yml`.