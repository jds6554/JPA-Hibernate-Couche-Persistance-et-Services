package ma.projet.service;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class HommeService implements IDao<Homme> {

    @Override
    public boolean create(Homme o) {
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
    public boolean update(Homme o) {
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
    public boolean delete(Homme o) {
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
    public Homme findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Homme.class, id);
        }
    }

    @Override
    public List<Homme> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Homme", Homme.class).list();
        }
    }

    // 1. Afficher les epouses d'un homme entre deux dates
    public void afficherEpousesEntreDates(Homme homme, Date dateDebut, Date dateFin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Femme> epouses = session.createQuery(
                    "SELECT m.femme FROM Mariage m WHERE m.homme.id = :hommeId " +
                    "AND m.dateDebut BETWEEN :d1 AND :d2", Femme.class)
                    .setParameter("hommeId", homme.getId())
                    .setParameter("d1", dateDebut)
                    .setParameter("d2", dateFin)
                    .list();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Epouses de " + homme.getNom() + " " + homme.getPrenom()
                    + " entre " + sdf.format(dateDebut) + " et " + sdf.format(dateFin) + " :");
            for (Femme f : epouses) {
                System.out.println("- " + f.getNom() + " " + f.getPrenom());
            }
        }
    }

    // 2. Afficher les mariages d'un homme donne avec les details
    public void afficherMariagesHomme(Homme homme) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Homme h = session.get(Homme.class, homme.getId());
            if (h == null) {
                System.out.println("Homme introuvable !");
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            System.out.println("Nom : " + h.getNom().toUpperCase() + " " + h.getPrenom().toUpperCase());

            List<Mariage> mariages = session.createQuery(
                    "FROM Mariage m WHERE m.homme.id = :hommeId ORDER BY m.dateDebut", Mariage.class)
                    .setParameter("hommeId", h.getId())
                    .list();

            System.out.println("Mariages En Cours :");
            int i = 1;
            for (Mariage m : mariages) {
                if (m.getDateFin() == null) {
                    System.out.printf("%d. Femme : %-15s Date Debut : %-12s Nbr Enfants : %d%n",
                            i++,
                            m.getFemme().getNom().toUpperCase() + " " + m.getFemme().getPrenom().toUpperCase(),
                            sdf.format(m.getDateDebut()),
                            m.getNbrEnfant());
                }
            }

            System.out.println("\nMariages echoues :");
            int j = 1;
            for (Mariage m : mariages) {
                if (m.getDateFin() != null) {
                    System.out.printf("%d. Femme : %-15s Date Debut : %s%nDate Fin : %-12s Nbr Enfants : %d%n",
                            j++,
                            m.getFemme().getNom().toUpperCase() + " " + m.getFemme().getPrenom().toUpperCase(),
                            sdf.format(m.getDateDebut()),
                            sdf.format(m.getDateFin()),
                            m.getNbrEnfant());
                }
            }
        }
    }
}
