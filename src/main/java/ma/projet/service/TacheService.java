package ma.projet.service;

import ma.projet.classes.EmployeTache;
import ma.projet.classes.Tache;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TacheService implements IDao<Tache> {

    @Override
    public boolean create(Tache o) {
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
    public boolean update(Tache o) {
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
    public boolean delete(Tache o) {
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
    public Tache findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Tache.class, id);
        }
    }

    @Override
    public List<Tache> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Tache", Tache.class).list();
        }
    }

    // 1. Afficher les taches dont le prix est superieur a 1000 DH (requete nommee)
    public List<Tache> findByPrixSup(double prix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery("Tache.findByPrixSup", Tache.class)
                    .setParameter("prix", prix)
                    .list();
        }
    }

    public void afficherTachesPrixSup1000() {
        List<Tache> taches = findByPrixSup(1000.0);
        System.out.println("Taches dont le prix est superieur a 1000 DH :");
        System.out.printf("%-5s %-15s %-10s%n", "Num", "Nom", "Prix");
        for (Tache t : taches) {
            System.out.printf("%-5d %-15s %.0f DH%n", t.getId(), t.getNom(), t.getPrix());
        }
    }

    // 2. Afficher les taches realisees entre deux dates
    public void afficherTachesRealiseesEntreDates(Date dateDebut, Date dateFin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<EmployeTache> list = session.createQuery(
                    "FROM EmployeTache et WHERE et.dateDebutReelle >= :d1 AND et.dateFinReelle <= :d2",
                    EmployeTache.class)
                    .setParameter("d1", dateDebut)
                    .setParameter("d2", dateFin)
                    .list();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Taches realisees entre " + sdf.format(dateDebut) + " et " + sdf.format(dateFin) + " :");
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
}
