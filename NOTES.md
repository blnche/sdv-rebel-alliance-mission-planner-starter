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