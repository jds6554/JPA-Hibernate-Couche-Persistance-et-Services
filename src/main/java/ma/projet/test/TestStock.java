package ma.projet.test;

import ma.projet.classes.Categorie;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.classes.Produit;
import ma.projet.service.CategorieService;
import ma.projet.service.CommandeService;
import ma.projet.service.LigneCommandeService;
import ma.projet.service.ProduitService;
import ma.projet.util.HibernateUtil;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TestStock {

    public static void main(String[] args) throws Exception {
        CategorieService categorieService = new CategorieService();
        ProduitService produitService = new ProduitService();
        CommandeService commandeService = new CommandeService();
        LigneCommandeService ligneCommandeService = new LigneCommandeService();

        // 1. Creation des categories
        Categorie cat1 = new Categorie("ORD", "Ordinateurs");
        Categorie cat2 = new Categorie("PER", "Peripheriques");
        categorieService.create(cat1);
        categorieService.create(cat2);

        // 2. Creation des produits
        Produit p1 = new Produit("ES12", 120f, cat1);
        Produit p2 = new Produit("ZR85", 100f, cat1);
        Produit p3 = new Produit("EE85", 200f, cat2);
        Produit p4 = new Produit("CL90", 80f, cat2);
        produitService.create(p1);
        produitService.create(p2);
        produitService.create(p3);
        produitService.create(p4);

        // 3. Creation des commandes
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Date d1 = sdf.parse("14/03/2013");
        Date d2 = sdf.parse("20/05/2013");

        Commande cmd1 = new Commande(d1);
        Commande cmd2 = new Commande(d2);
        commandeService.create(cmd1);
        commandeService.create(cmd2);

        // 4. Creation des lignes de commande
        ligneCommandeService.create(new LigneCommandeProduit(p1, cmd1, 7));
        ligneCommandeService.create(new LigneCommandeProduit(p2, cmd1, 14));
        ligneCommandeService.create(new LigneCommandeProduit(p3, cmd1, 5));
        ligneCommandeService.create(new LigneCommandeProduit(p4, cmd2, 3));

        // 5. Tests des methodes demandees
        System.out.println("=== 1. Produits par categorie ===");
        produitService.afficherProduitsParCategorie(cat1);

        System.out.println("\n=== 2. Produits commandes entre deux dates ===");
        Date debut = sdf.parse("01/03/2013");
        Date fin = sdf.parse("31/03/2013");
        produitService.afficherProduitsCommandesEntreDates(debut, fin);

        System.out.println("\n=== 3. Produits commandes dans une commande donnee ===");
        produitService.afficherProduitsParCommande(cmd1);

        System.out.println("\n=== 4. Produits dont le prix > 100 DH (Requete nommee) ===");
        produitService.afficherProduitsPrixSup100();

        HibernateUtil.shutdown();
    }
}
