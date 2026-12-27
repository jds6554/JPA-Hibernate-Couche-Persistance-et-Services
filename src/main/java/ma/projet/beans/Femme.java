package ma.projet.beans;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "femme")
@NamedQueries({
    @NamedQuery(
        name = "Femme.findMarieesAuMoinsDeuxFois",
        query = "SELECT f FROM Femme f WHERE SIZE(f.mariages) >= 2"
    )
})
@NamedNativeQueries({
    @NamedNativeQuery(
        name = "Femme.nbrEnfantsEntreDates",
        query = "SELECT COALESCE(SUM(m.nbrEnfant), 0) FROM mariage m " +
                "WHERE m.femme = :femmeId AND m.dateDebut BETWEEN :d1 AND :d2"
    )
})
public class Femme extends Personne {

    @OneToMany(mappedBy = "femme", fetch = FetchType.LAZY)
    private List<Mariage> mariages;

    public Femme() {
    }

    public Femme(String nom, String prenom, String telephone, String adresse, Date dateNaissance) {
        super(nom, prenom, telephone, adresse, dateNaissance);
    }

    public List<Mariage> getMariages() {
        return mariages;
    }

    public void setMariages(List<Mariage> mariages) {
        this.mariages = mariages;
    }
}
