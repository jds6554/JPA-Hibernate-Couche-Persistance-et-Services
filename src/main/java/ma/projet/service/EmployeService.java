package ma.projet.service;

import ma.projet.classes.Employe;
import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.List;

public class EmployeService implements IDao<Employe> {

    @Override
    public boolean create(Employe o) {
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
    public boolean update(Employe o) {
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
    public boolean delete(Employe o) {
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
    public Employe findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Employe.class, id);
        }
    }

    @Override
    public List<Employe> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Employe", Employe.class).list();
        }
    }

    // 1. Afficher la liste des taches realisees par un employe
    public void afficherTachesRealiseesParEmploye(Employe employe) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<EmployeTache> list = session.createQuery(
                    "FROM EmployeTache et WHERE et.employe.id = :empId", EmployeTache.class)
                    .setParameter("empId", employe.getId())
                    .list();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Taches realisees par " + employe.getPrenom() + " " + employe.getNom() + " :");
            System.out.printf("%-5s %-15s %-18s %-18s%n", "Num", "Nom", "Date Debut Reelle", "Date Fin Reelle");
            for (EmployeTache et : list) {
                System.out.printf("%-5d %-15s %-18s %-18s%n",
                        et.getTache().getId(),
                        et.getTache().getNom(),
                        sdf.format(et.getDateDebutReelle()),
                        sdf.format(et.getDateFinReelle()));
            }
        }
    }

    // 2. Afficher la liste des projets geres par un employe
    public void afficherProjetsGeresParEmploye(Employe employe) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Projet> projets = session.createQuery(
                    "FROM Projet p WHERE p.chefProjet.id = :empId", Projet.class)
                    .setParameter("empId", employe.getId())
                    .list();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Projets geres par " + employe.getPrenom() + " " + employe.getNom() + " :");
            System.out.printf("%-5s %-20s %-15s %-15s%n", "Id", "Nom", "Date Debut", "Date Fin");
            for (Projet p : projets) {
                System.out.printf("%-5d %-20s %-15s %-15s%n",
                        p.getId(),
                        p.getNom(),
                        sdf.format(p.getDateDebut()),
                        sdf.format(p.getDateFin()));
            }
        }
    }
}
