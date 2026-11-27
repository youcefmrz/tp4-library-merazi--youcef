# TP 4 – From Class Diagrams to Java

Projet Maven Java 17 conforme aux parties A à E du sujet.

## Ouvrir dans VS Code
1. Décompressez `tp4-library-model.zip`.
2. Dans VS Code : **File > Open Folder** puis choisissez le dossier `tp4-library-model`.
3. Vérifiez que JDK 17+ et les extensions **Extension Pack for Java** sont installés.
4. Ouvrez un terminal dans le dossier du projet et exécutez :

```bash
mvn test
```

Les tests sont dans `src/test/java/library/model/ModelTest.java`.
Le code Java est dans `src/main/java/library/model/`.

## Diagrammes
- `library-model.puml` : modèle du domaine (Part A).
- `library-design.puml` : diagramme de conception avec opérations et types (Part B).
- `object-diagram.puml` : diagramme d'objets du scénario demandé (Part E).
- Les fichiers PlantUML sont prêts à être exportés en PNG avec l'extension PlantUML de VS Code ou PlantUML server.

## Table de navigabilité (Part B)

| Association | Direction(s) | Needed by |
|---|---|---|
| Member–Loan | Member ↔ Loan | borrow, consultation de l'historique des prêts |
| Loan–Copy | Loan ↔ Copy | close, getCurrentLoan, historique des prêts d'un exemplaire |
| Member–Reservation | Member ↔ Reservation | reserve, consultation des réservations du membre |
| Reservation–Book | Reservation → Book et Book → Reservation | reserve, firstReservation |
| Book–Copy | Book ↔ Copy | création d'un exemplaire, availableCopies |
| Book–Author | Book ↔ Author | addAuthor, consultation des auteurs et de leurs livres |

## Questions (a) à (f)

**(a)** Le constructeur de `Loan` n'est pas public : un prêt doit être créé uniquement par `Member.borrow`. Sinon, une autre classe pourrait créer un prêt sans vérifier la limite du membre ou la disponibilité de l'exemplaire, et les liens entre objets pourraient devenir incohérents.

**(b)** Le constructeur de `Book` exige un premier auteur non nul et l'ajoute immédiatement. Ainsi, chaque livre créé possède au moins un auteur. La multiplicité `1..*` du côté des auteurs est garantie pour les livres. En revanche, la multiplicité minimale d'un livre pour chaque auteur (un auteur doit avoir au moins un livre) n'est pas garantie par les constructeurs ; elle pourrait être contrôlée à la validation du modèle ou à la sauvegarde.

**(c)** Les getters renvoient des vues non modifiables avec `Collections.unmodifiableList`. Le code client peut consulter les collections sans ajouter ou supprimer directement des éléments et casser les associations bidirectionnelles.

**(d)** `isLate(LocalDate today)` reçoit la date courante en paramètre pour que le résultat soit déterministe et testable. Le diagramme simplifie la signature ; il n'est pas nécessairement faux, mais il cache la dépendance à la date.

**(e)** Dans cette conception, `StudentMember` et `TeacherMember` sont des sous-classes distinctes. Transformer un étudiant en enseignant implique de créer un nouvel objet enseignant et de transférer les données/associations nécessaires. Une autre conception consiste à garder une classe `Member` et représenter le type/role par un objet ou une stratégie `MemberCategory` qui fournit la limite de prêts ; on peut alors changer la catégorie sans changer la classe de l'objet.

**(f)** Les associations bidirectionnelles dans le code sont Author–Book, Book–Copy, Member–Loan, Copy–Loan, Member–Reservation et Book–Reservation. Une association bidirectionnelle facilite la navigation depuis les deux côtés, mais coûte de la mémoire et impose de maintenir les deux extrémités synchronisées à chaque ajout ou suppression.

## Notes
- `Loan` et `Reservation` ont des constructeurs à visibilité package : leur création passe par les méthodes métier prévues.
- La durée d'un prêt est de 14 jours ; un prêt devient en retard le lendemain de sa date d'échéance.
- `Book.firstReservation()` renvoie `null` si aucune réservation n'existe.
