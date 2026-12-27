package ma.projet.test;

import ma.projet.classes.Employe;
import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.service.EmployeService;
import ma.projet.service.EmployeTacheService;
import ma.projet.service.ProjetService;
import ma.projet.service.TacheService;
import ma.projet.util.HibernateUtil;

import java.text.SimpleDateFormat;

public class TestProjet {

    public static void main(String[] args) throws Exception {
        EmployeService employeService = new EmployeService();
        ProjetService projetService = new ProjetService();
        TacheService tacheService = new TacheService();
        EmployeTacheService employeTacheService = new EmployeTacheService();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        // 1. Creation des employes
        Employe emp1 = new Employe("Alami", "Youssef", "0612345678");
        Employe emp2 = new Employe("Bennani", "Sara", "0698765432");
        employeService.create(emp1);
        employeService.create(emp2);

        // 2. Creation d'un projet
        Projet proj1 = new Projet("Gestion de stock", sdf.parse("14/01/2013"), sdf.parse("30/06/2013"), emp1);
        projetService.create(proj1);

        // 3. Creation des taches
        Tache t1 = new Tache("Analyse", sdf.parse("01/02/2013"), sdf.parse("28/02/2013"), 1500.0, proj1);
        Tache t2 = new Tache("Conception", sdf.parse("01/03/2013"), sdf.parse("20/03/2013"), 900.0, proj1);
        Tache t3 = new Tache("Developpement", sdf.parse("01/04/2013"), sdf.parse("30/04/2013"), 2500.0, proj1);
        tacheService.create(t1);
        tacheService.create(t2);
        tacheService.create(t3);

        // 4. Affectation des taches aux employes avec dates reelles
        employeTacheService.create(new EmployeTache(emp1, t1, sdf.parse("10/02/2013"), sdf.parse("20/02/2013")));
        employeTacheService.create(new EmployeTache(emp2, t2, sdf.parse("10/03/2013"), sdf.parse("15/03/2013")));
        employeTacheService.create(new EmployeTache(emp1, t3, sdf.parse("10/04/2013"), sdf.parse("25/04/2013")));

        // 5. Tests des methodes demandees
        System.out.println("=== 1. Taches realisees par un employe ===");
        employeService.afficherTachesRealiseesParEmploye(emp1);

        System.out.println("\n=== 2. Projets geres par un employe ===");
        employeService.afficherProjetsGeresParEmploye(emp1);

        System.out.println("\n=== 3. Taches planifiees pour un projet ===");
        projetService.afficherTachesPlanifiees(proj1);

        System.out.println("\n=== 4. Taches realisees avec dates reelles ===");
        projetService.afficherTachesRealisees(proj1);

        System.out.println("\n=== 5. Taches dont le prix > 1000 DH (Requete nommee) ===");
        tacheService.afficherTachesPrixSup1000();

        System.out.println("\n=== 6. Taches realisees entre deux dates ===");
        tacheService.afficherTachesRealiseesEntreDates(sdf.parse("01/03/2013"), sdf.parse("30/04/2013"));

        HibernateUtil.shutdown();
    }
}
