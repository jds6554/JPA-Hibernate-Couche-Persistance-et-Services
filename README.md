# JPA & Hibernate : Couche Persistance et Services

Ce projet regroupe trois exercices pratiques (TP) développés en **Java 8** avec **Hibernate / JPA** illustrant la mise en place d'une couche de persistance, d'une couche DAO générique (`IDao<T>`) et d'une couche service.

## Architecture du projet

- `ma.projet.classes` / `ma.projet.beans` : Entités JPA et clés composites (`@EmbeddedId`, `@NamedQuery`, `@NamedNativeQuery`, `@Inheritance`).
- `ma.projet.dao` : Interface générique `IDao<T>`.
- `ma.projet.service` : Implémentations des services et requêtes HQL / Criteria API / SQL natif.
- `ma.projet.util` : `HibernateUtil` configuré via `application.properties`.
- `ma.projet.test` : Programmes de test pour valider chaque fonctionnalité.

## Exercices inclus

1. **Exercice 1 — Gestion de stock** (`TestStock.java`)
   - Entités : `Categorie`, `Produit`, `Commande`, `LigneCommandeProduit`
   - Produits par catégorie, produits commandés entre deux dates, détails d'une commande, requête nommée (`prix > 100 DH`).

2. **Exercice 2 — Gestion de projets** (`TestProjet.java`)
   - Entités : `Employe`, `Projet`, `Tache`, `EmployeTache`
   - Tâches réalisées par employé, projets gérés, tâches planifiées et réalisées avec dates réelles, requête nommée (`prix > 1000 DH`).

3. **Exercice 3 — Gestion de l'état civil** (`TestEtatCivil.java`)
   - Entités : `Personne`, `Homme`, `Femme`, `Mariage`
   - Épouses entre deux dates, femme la plus âgée, requête native nommée (nombre d'enfants), requête nommée (femmes mariées ≥ 2 fois), API Criteria (hommes mariés à 4 femmes), détails des mariages (en cours / échoués).

## Exécution

1. Ouvrir le projet en tant que projet **Maven** dans votre IDE (IntelliJ IDEA, Eclipse, etc.).
2. Par défaut, `src/main/resources/application.properties` utilise **H2** (base en mémoire) pour une exécution immédiate. Pour utiliser **MySQL**, décommentez les propriétés MySQL dans `application.properties`.
3. Exécuter les classes de test dans `src/main/java/ma/projet/test/` :
   - `TestStock`
   - `TestProjet`
   - `TestEtatCivil`
