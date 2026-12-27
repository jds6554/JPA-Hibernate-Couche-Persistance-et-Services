package ma.projet.service;

import ma.projet.classes.Categorie;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.classes.Produit;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProduitService implements IDao<Produit> {

    @Override
    public boolean create(Produit o) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(o);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Produit o) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.update(o);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Produit o) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.delete(o);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Produit findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Produit.class, id);
        }
    }

    @Override
    public List<Produit> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Produit", Produit.class).list();
        }
    }

    // 1. Afficher la liste des produits par categorie
    public List<Produit> findByCategorie(Categorie categorie) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Produit p WHERE p.categorie = :cat", Produit.class)
                    .setParameter("cat", categorie)
                    .list();
        }
    }

    public void afficherProduitsParCategorie(Categorie categorie) {
        List<Produit> produits = findByCategorie(categorie);
        System.out.println("Produits de la categorie : " + categorie.getLibelle());
        System.out.printf("%-12s %-10s%n", "Reference", "Prix");
        for (Produit p : produits) {
            System.out.printf("%-12s %.0f DH%n", p.getReference(), p.getPrix());
        }
    }

    // 2. Afficher les produits commandes entre deux dates
    public List<Produit> findProduitsCommandesEntreDates(Date dateDebut, Date dateFin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT DISTINCT l.produit FROM LigneCommandeProduit l " +
                    "WHERE l.commande.date BETWEEN :d1 AND :d2", Produit.class)
                    .setParameter("d1", dateDebut)
                    .setParameter("d2", dateFin)
                    .list();
        }
    }

    public void afficherProduitsCommandesEntreDates(Date dateDebut, Date dateFin) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        List<Produit> produits = findProduitsCommandesEntreDates(dateDebut, dateFin);
        System.out.println("Produits commandes entre " + sdf.format(dateDebut) + " et " + sdf.format(dateFin) + " :");
        System.out.printf("%-12s %-10s%n", "Reference", "Prix");
        for (Produit p : produits) {
            System.out.printf("%-12s %.0f DH%n", p.getReference(), p.getPrix());
        }
    }

    // 3. Afficher les produits commandes dans une commande donnee
    public void afficherProduitsParCommande(Commande commande) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Commande cmd = session.get(Commande.class, commande.getId());
            if (cmd == null) {
                System.out.println("Commande introuvable !");
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
            System.out.println("Commande : " + cmd.getId() + "     Date : " + sdf.format(cmd.getDate()));
            System.out.println("Liste des produits :");
            System.out.printf("%-12s %-10s %-10s%n", "Reference", "Prix", "Quantite");

            List<LigneCommandeProduit> lignes = session.createQuery(
                    "FROM LigneCommandeProduit l WHERE l.commande.id = :cmdId", LigneCommandeProduit.class)
                    .setParameter("cmdId", cmd.getId())
                    .list();

            for (LigneCommandeProduit l : lignes) {
                Produit p = l.getProduit();
                System.out.printf("%-12s %-10s %-10d%n",
                        p.getReference(),
                        String.format("%.0f DH", p.getPrix()),
                        l.getQuantite());
            }
        }
    }

    // 4. Afficher la liste des produits dont le prix est superieur a 100 DH (requete nommee)
    public List<Produit> findByPrixSup(float prix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery("Produit.findByPrixSup", Produit.class)
                    .setParameter("prix", prix)
                    .list();
        }
    }

    public void afficherProduitsPrixSup100() {
        List<Produit> produits = findByPrixSup(100f);
        System.out.println("Produits dont le prix est superieur a 100 DH :");
        System.out.printf("%-12s %-10s%n", "Reference", "Prix");
        for (Produit p : produits) {
            System.out.printf("%-12s %.0f DH%n", p.getReference(), p.getPrix());
        }
    }
}
