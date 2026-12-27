package ma.projet.service;

import ma.projet.beans.Femme;
import ma.projet.beans.Mariage;
import ma.projet.dao.IDao;
import ma.projet.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.Date;
import java.util.List;

public class FemmeService implements IDao<Femme> {

    @Override
    public boolean create(Femme o) {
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
    public boolean update(Femme o) {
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
    public boolean delete(Femme o) {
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
    public Femme findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Femme.class, id);
        }
    }

    @Override
    public List<Femme> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Femme", Femme.class).list();
        }
    }

    // Femme la plus agee
    public Femme findFemmePlusAgee() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Femme> list = session.createQuery(
                    "FROM Femme f ORDER BY f.dateNaissance ASC", Femme.class)
                    .setMaxResults(1)
                    .list();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    // 1. Requete native nommee : nombre d'enfants d'une femme entre deux dates
    public int nombreEnfantsEntreDates(Femme femme, Date dateDebut, Date dateFin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Object result = session.createNamedQuery("Femme.nbrEnfantsEntreDates")
                    .setParameter("femmeId", femme.getId())
                    .setParameter("d1", dateDebut)
                    .setParameter("d2", dateFin)
                    .getSingleResult();
            return result != null ? ((Number) result).intValue() : 0;
        }
    }

    // 2. Requete nommee : femmes mariees au moins deux fois
    public List<Femme> findMarieesAuMoinsDeuxFois() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNamedQuery("Femme.findMarieesAuMoinsDeuxFois", Femme.class).list();
        }
    }

    // 3. API Criteria : nombre d'hommes maries a quatre femmes entre deux dates
    public long nombreHommesMariesQuatreFemmesEntreDates(Date dateDebut, Date dateFin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Integer> cq = cb.createQuery(Integer.class);
            Root<Mariage> root = cq.from(Mariage.class);

            cq.select(root.get("homme").get("id"))
              .where(cb.between(root.get("dateDebut"), dateDebut, dateFin))
              .groupBy(root.get("homme").get("id"))
              .having(cb.equal(cb.count(root.get("femme")), 4L));

            List<Integer> hommeIds = session.createQuery(cq).getResultList();
            return hommeIds.size();
        }
    }
}
