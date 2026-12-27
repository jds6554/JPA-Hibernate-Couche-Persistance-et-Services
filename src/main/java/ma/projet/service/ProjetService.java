package ma.projet.service;

import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ProjetService implements IDao<Projet> {

    @Override
    public boolean create(Projet o) {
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
    public boolean update(Projet o) {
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
    public boolean delete(Projet o) {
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
    public Projet findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Projet.class, id);
        }
    }

    @Override
    public List<Projet> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Projet", Projet.class).list();
        }
    }

    // 1. Afficher la liste des taches planifiees pour un projet
    public void afficherTachesPlanifiees(Projet projet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Tache> taches = session.createQuery(
                    "FROM Tache t WHERE t.projet.id = :projId", Tache.class)
                    .setParameter("projId", projet.getId())
                    .list();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Taches planifiees pour le projet : " + projet.getNom());
            System.out.printf("%-5s %-15s %-15s %-15s %-10s%n", "Num", "Nom", "Date Debut", "Date Fin", "Prix");
            for (Tache t : taches) {
                System.out.printf("%-5d %-15s %-15s %-15s %.0f DH%n",
                        t.getId(),
                        t.getNom(),
                        sdf.format(t.getDateDebut()),
                        sdf.format(t.getDateFin()),
                        t.getPrix());
            }
        }
    }

    // 2. Afficher la liste des taches realisees avec les dates reelles
    public void afficherTachesRealisees(Projet projet) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Projet p = session.get(Projet.class, projet.getId());
            if (p == null) {
                System.out.println("Projet introuvable !");
                return;
            }
            SimpleDateFormat sdfHeader = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
            SimpleDateFormat sdfRow = new SimpleDateFormat("dd/MM/yyyy");

            System.out.println("Projet : " + p.getId() + "      Nom : " + p.getNom()
                    + "     Date debut : " + sdfHeader.format(p.getDateDebut()));
            System.out.println("Liste des taches:");
            System.out.printf("%-4s %-15s %-20s %-20s%n",
                    "Num", "Nom", "Date Debut Reelle", "Date Fin Reelle");

            List<EmployeTache> list = session.createQuery(
                    "FROM EmployeTache et WHERE et.tache.projet.id = :projId", EmployeTache.class)
                    .setParameter("projId", p.getId())
                    .list();

            for (EmployeTache et : list) {
                System.out.printf("%-4d %-15s %-20s %-20s%n",
                        et.getTache().getId(),
                        et.getTache().getNom(),
                        sdfRow.format(et.getDateDebutReelle()),
                        sdfRow.format(et.getDateFinReelle()));
            }
        }
    }
}
