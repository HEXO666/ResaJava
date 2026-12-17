package resalab;

/**
 * Une réservation relie un utilisateur et une ressource
 * pour un créneau : un jour, une heure de début et une heure de fin.
 */
public class Reservation {

    // Les statuts possibles :
    //   EN_ATTENTE --> VALIDEE ou REFUSEE   (décision de l'admin)
    //   EN_ATTENTE ou VALIDEE --> ANNULEE   (annulation)
    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String VALIDEE = "VALIDEE";
    public static final String REFUSEE = "REFUSEE";
    public static final String ANNULEE = "ANNULEE";

    // Compteur partagé, pour donner un id différent à chaque réservation
    private static int compteur = 0;

    private int id;
    private Utilisateur utilisateur;   // qui réserve ?
    private Ressource ressource;       // quoi ? (une Salle ou un Materiel)
    private String jour;               // exemple : "2026-12-15"
    private int heureDebut;            // exemple : 10
    private int heureFin;              // exemple : 12
    private int effectif;              // nombre de personnes
    private String statut;             // une des constantes ci-dessus

    public Reservation(Utilisateur utilisateur, Ressource ressource, String jour,
                       int heureDebut, int heureFin, int effectif) {
        compteur++;
        this.id = compteur;
        this.utilisateur = utilisateur;
        this.ressource = ressource;
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.effectif = effectif;
        this.statut = EN_ATTENTE;      // statut de départ
    }

    public int getId() { return id; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public Ressource getRessource() { return ressource; }
    public String getJour() { return jour; }
    public int getHeureDebut() { return heureDebut; }
    public int getHeureFin() { return heureFin; }
    public int getEffectif() { return effectif; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    /** Une réservation active (en attente ou validée) bloque le créneau. */
    public boolean estActive() {
        return statut.equals(EN_ATTENTE) || statut.equals(VALIDEE);
    }

    /**
     * Renvoie true si les deux réservations se gênent :
     * même ressource, même jour, et des heures en commun.
     *
     * Exemples : 10h-12h et 11h-13h se chevauchent.
     *            10h-12h et 12h-14h ne se chevauchent pas.
     */
    public boolean chevauche(Reservation autre) {
        boolean memeRessource = ressource.getId() == autre.ressource.getId();
        boolean memeJour = jour.equals(autre.jour);
        // Chacune commence avant que l'autre soit finie
        boolean heuresCommunes = heureDebut < autre.heureFin && autre.heureDebut < heureFin;

        return memeRessource && memeJour && heuresCommunes;
    }

    public void afficher() {
        System.out.println("#" + id + " | " + jour + " " + heureDebut + "h-" + heureFin + "h | "
                + ressource.getNom() + " | " + utilisateur.getNom() + " | " + statut);
    }
}
