package ma.projet.test;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.service.FemmeService;
import ma.projet.service.HommeService;
import ma.projet.service.MariageService;
import ma.projet.util.HibernateUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TestEtatCivil {

    public static void main(String[] args) throws Exception {
        HommeService hommeService = new HommeService();
        FemmeService femmeService = new FemmeService();
        MariageService mariageService = new MariageService();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        // 1. Creation de 10 femmes
        Femme f1 = new Femme("RAMI", "SALIMA", "0600000001", "Casablanca", sdf.parse("12/05/1970"));
        Femme f2 = new Femme("ALI", "AMAL", "0600000002", "Rabat", sdf.parse("20/08/1975"));
        Femme f3 = new Femme("ALAOUI", "WAFA", "0600000003", "Fes", sdf.parse("03/11/1980"));
        Femme f4 = new Femme("ALAMI", "KARIMA", "0600000004", "Marrakech", sdf.parse("15/02/1968"));
        Femme f5 = new Femme("BENALI", "NADIA", "0600000005", "Tanger", sdf.parse("10/01/1960")); // plus agee
        Femme f6 = new Femme("TAZI", "SAMIRA", "0600000006", "Agadir", sdf.parse("22/04/1982"));
        Femme f7 = new Femme("CHRAIBI", "LAILA", "0600000007", "Meknes", sdf.parse("19/07/1985"));
        Femme f8 = new Femme("IDRISSI", "HIND", "0600000008", "Oujda", sdf.parse("30/09/1988"));
        Femme f9 = new Femme("BERRADA", "SOUAD", "0600000009", "Kenitra", sdf.parse("14/12/1978"));
        Femme f10 = new Femme("FILALI", "MERIEM", "0600000010", "Tetouan", sdf.parse("05/06/1990"));

        femmeService.create(f1); femmeService.create(f2); femmeService.create(f3);
        femmeService.create(f4); femmeService.create(f5); femmeService.create(f6);
        femmeService.create(f7); femmeService.create(f8); femmeService.create(f9);
        femmeService.create(f10);

        // 2. Creation de 5 hommes
        Homme h1 = new Homme("SAFI", "SAID", "0611111111", "Casablanca", sdf.parse("01/01/1965"));
        Homme h2 = new Homme("MANSOURI", "KARIM", "0611111112", "Rabat", sdf.parse("15/03/1970"));
        Homme h3 = new Homme("KADIRI", "OMAR", "0611111113", "Fes", sdf.parse("20/06/1972"));
        Homme h4 = new Homme("ZIANI", "TARIK", "0611111114", "Tanger", sdf.parse("10/10/1975"));
        Homme h5 = new Homme("NACIRI", "HICHAM", "0611111115", "Marrakech", sdf.parse("05/04/1980"));

        hommeService.create(h1); hommeService.create(h2); hommeService.create(h3);
        hommeService.create(h4); hommeService.create(h5);

        // Creation des mariages (h1 marie 4 fois : 3 en cours, 1 echoue)
        mariageService.create(new Mariage(h1, f4, sdf.parse("03/09/1989"), sdf.parse("03/09/1990"), 0));
        mariageService.create(new Mariage(h1, f1, sdf.parse("03/09/1990"), null, 4));
        mariageService.create(new Mariage(h1, f2, sdf.parse("03/09/1995"), null, 2));
        mariageService.create(new Mariage(h1, f3, sdf.parse("04/11/2000"), null, 3));

        // f4 mariee une deuxieme fois avec h2
        mariageService.create(new Mariage(h2, f4, sdf.parse("10/05/1992"), null, 2));
        // f6 mariee deux fois
        mariageService.create(new Mariage(h2, f6, sdf.parse("01/01/2005"), sdf.parse("01/01/2008"), 1));
        mariageService.create(new Mariage(h3, f6, sdf.parse("15/06/2010"), null, 2));

        // 3. Afficher la liste des femmes
        System.out.println("=== 1. Liste des femmes ===");
        for (Femme f : femmeService.findAll()) {
            System.out.println("- " + f.getNom() + " " + f.getPrenom() + " (Nee le " + sdf.format(f.getDateNaissance()) + ")");
        }

        // 4. Afficher la femme la plus agee
        System.out.println("\n=== 2. Femme la plus agee ===");
        Femme plusAgee = femmeService.findFemmePlusAgee();
        if (plusAgee != null) {
            System.out.println(plusAgee.getNom() + " " + plusAgee.getPrenom() + " (Nee le " + sdf.format(plusAgee.getDateNaissance()) + ")");
        }

        // 5. Afficher les epouses d'un homme donne entre deux dates
        System.out.println("\n=== 3. Epouses de SAFI SAID entre 1990 et 2001 ===");
        Date d1 = sdf.parse("01/01/1990");
        Date d2 = sdf.parse("31/12/2001");
        hommeService.afficherEpousesEntreDates(h1, d1, d2);

        // 6. Afficher le nombre d'enfants d'une femme entre deux dates
        System.out.println("\n=== 4. Nombre d'enfants de SALIMA RAMI entre 1989 et 2005 ===");
        int nbrEnfants = femmeService.nombreEnfantsEntreDates(f1, sdf.parse("01/01/1989"), sdf.parse("31/12/2005"));
        System.out.println("Nombre d'enfants : " + nbrEnfants);

        // 7. Afficher les femmes mariees deux fois ou plus
        System.out.println("\n=== 5. Femmes mariees deux fois ou plus ===");
        List<Femme> mariees2Fois = femmeService.findMarieesAuMoinsDeuxFois();
        for (Femme f : mariees2Fois) {
            System.out.println("- " + f.getNom() + " " + f.getPrenom());
        }

        // 8. Afficher le nombre d'hommes maries a quatre femmes entre deux dates (Criteria)
        System.out.println("\n=== 6. Nombre d'hommes maries a 4 femmes entre 1985 et 2005 ===");
        long nbrHommes4Femmes = femmeService.nombreHommesMariesQuatreFemmesEntreDates(
                sdf.parse("01/01/1985"), sdf.parse("31/12/2005"));
        System.out.println("Nombre d'hommes : " + nbrHommes4Femmes);

        // 9. Afficher les mariages d'un homme avec tous les details
        System.out.println("\n=== 7. Mariages de SAFI SAID ===");
        hommeService.afficherMariagesHomme(h1);

        HibernateUtil.shutdown();
    }
}
