package resalab;

/**
 * Une ressource = quelque chose que l'on peut réserver (une salle ou un matériel).
 *
 * La classe est ABSTRAITE : on ne peut pas écrire "new Ressource(...)".
 * On crée toujours une Salle ou un Materiel, qui héritent de cette classe.
 */
public abstract class Ressource {

    // "static" : ce compteur est partagé par toutes les ressources.
    // Il sert à donner un numéro (id) différent à chacune.
    private static int compteur = 0;

    // Attributs privés (encapsulation) : on y accède avec les getters
    private int id;
    private String nom;
    private String localisation;
    private boolean active;

    public Ressource(String nom, String localisation) {
        compteur++;
        this.id = compteur;
        this.nom = nom;                   // this.nom = l'attribut, nom = le paramètre
        this.localisation = localisation;
        this.active = true;               // une nouvelle ressource est utilisable
    }

    // ---------- Getters et setters ----------

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getLocalisation() { return localisation; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    // ---------- Méthodes abstraites ----------
    // Pas de code ici : chaque classe fille doit écrire sa propre version.

    /** Renvoie true si l'utilisateur u a le droit de réserver cette ressource. */
    public abstract boolean estReservablePar(Utilisateur u);

    /** Affiche la ressource sur une ligne. */
    public abstract void afficher();
}
