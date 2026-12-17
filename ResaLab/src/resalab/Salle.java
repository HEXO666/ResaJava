package resalab;

/**
 * Une salle est une ressource (héritage : "extends Ressource")
 * qui possède en plus une capacité et un type.
 */
public class Salle extends Ressource {

    // Les types de salle possibles ("static final" = constante)
    public static final String COURS = "COURS";
    public static final String LABO_INFO = "LABO_INFO";
    public static final String LABO_RESEAU = "LABO_RESEAU";
    public static final String AMPHI = "AMPHI";

    private int capacite;   // nombre de places
    private String type;    // une des constantes ci-dessus

    // Deux constructeurs avec des paramètres différents : c'est la SURCHARGE.

    /** Constructeur 1 : sans type, on crée une salle de cours. */
    public Salle(String nom, String localisation, int capacite) {
        this(nom, localisation, capacite, COURS);   // appelle le constructeur 2
    }

    /** Constructeur 2 : on précise le type. */
    public Salle(String nom, String localisation, int capacite, String type) {
        super(nom, localisation);                   // appelle le constructeur de Ressource
        this.capacite = capacite;
        this.type = type;
    }

    public int getCapacite() { return capacite; }
    public String getType() { return type; }

    // @Override : on REDÉFINIT une méthode de la classe mère

    /** Règle : un étudiant ne peut pas réserver un amphi. */
    @Override
    public boolean estReservablePar(Utilisateur u) {
        if (!isActive()) {
            return false;
        }
        // On compare deux String avec equals(), jamais avec ==
        if (type.equals(AMPHI) && u.getRole().equals(Utilisateur.ETUDIANT)) {
            return false;
        }
        return true;
    }

    @Override
    public void afficher() {
        String texte = "[" + getId() + "] Salle " + getNom()
                + " (" + type + ", " + capacite + " places, " + getLocalisation() + ")";
        if (!isActive()) {
            texte = texte + " - INACTIVE";
        }
        System.out.println(texte);
    }
}
