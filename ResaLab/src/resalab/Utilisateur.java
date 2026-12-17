package resalab;

/**
 * Une personne qui utilise l'application.
 * Son rôle (étudiant, enseignant ou admin) détermine ce qu'elle peut faire.
 */
public class Utilisateur {

    // Les rôles possibles ("static final" = constante)
    public static final String ETUDIANT = "ETUDIANT";
    public static final String ENSEIGNANT = "ENSEIGNANT";
    public static final String ADMIN = "ADMIN";

    // Compteur partagé, pour donner un id différent à chaque utilisateur
    private static int compteur = 0;

    private int id;
    private String nom;
    private String email;
    private String role;    // une des constantes ci-dessus

    public Utilisateur(String nom, String email, String role) {
        compteur++;
        this.id = compteur;
        this.nom = nom;
        this.email = email;
        this.role = role;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getRole() { return role; }

    /** Renvoie true si l'utilisateur est administrateur. */
    public boolean estAdmin() {
        return role.equals(ADMIN);
    }

    public void afficher() {
        System.out.println("[" + id + "] " + nom + " <" + email + "> - " + role);
    }
}
