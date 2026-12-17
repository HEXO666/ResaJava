package resalab;

/**
 * Un matériel (projecteur, PC portable...) est une ressource
 * qui peut tomber en panne.
 */
public class Materiel extends Ressource {

    private String categorie;
    private String numeroSerie;
    private boolean enPanne;

    public Materiel(String nom, String localisation, String categorie, String numeroSerie) {
        super(nom, localisation);   // appelle le constructeur de Ressource
        this.categorie = categorie;
        this.numeroSerie = numeroSerie;
        this.enPanne = false;       // un nouveau matériel fonctionne
    }

    public String getCategorie() { return categorie; }
    public String getNumeroSerie() { return numeroSerie; }
    public boolean isEnPanne() { return enPanne; }
    public void setEnPanne(boolean enPanne) { this.enPanne = enPanne; }

    /** Règle : il faut que le matériel soit actif ET qu'il ne soit pas en panne. */
    @Override
    public boolean estReservablePar(Utilisateur u) {
        return isActive() && !enPanne;
    }

    @Override
    public void afficher() {
        String texte = "[" + getId() + "] Matériel " + getNom()
                + " (" + categorie + ", S/N " + numeroSerie + ", " + getLocalisation() + ")";
        if (enPanne) {
            texte = texte + " - EN PANNE";
        }
        System.out.println(texte);
    }
}
