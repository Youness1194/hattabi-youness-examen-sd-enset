package ma.enset.bank.beneficiary;

import jakarta.persistence.*;

@Entity
public class Beneficiary {
    @Id
    public String id;
    public String nom, prenom, rib;
    @Enumerated(EnumType.STRING)
    @Column(name = "person_type")
    public Api.PersonType type;

    public Beneficiary() {
    }

    public Beneficiary(String id, String nom, String prenom, String rib, Api.PersonType type) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }
}