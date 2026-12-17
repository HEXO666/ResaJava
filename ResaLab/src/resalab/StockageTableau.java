package resalab;

/**
 * Range les réservations dans un tableau.
 *
 * Un tableau a une taille fixe (ici 100 cases). La variable "nb" compte les
 * cases remplies : elles vont de 0 à nb - 1, les autres contiennent null.
 */
public class StockageTableau implements StockageReservations {

    public static final int MAX = 100;

    private Reservation[] reservations = new Reservation[MAX];
    private int nb = 0;

    @Override
    public boolean ajouter(Reservation r) {
        if (r == null || nb >= MAX) {
            return false;           // rien à ajouter, ou tableau plein
        }
        reservations[nb] = r;       // nb est aussi l'indice de la première case vide
        nb++;
        return true;
    }

    @Override
    public Reservation trouver(int id) {
        for (int i = 0; i < nb; i++) {
            if (reservations[i].getId() == id) {
                return reservations[i];
            }
        }
        return null;                // pas trouvée
    }

    /** Renvoie un nouveau tableau qui contient seulement les cases remplies. */
    @Override
    public Reservation[] lister() {
        Reservation[] copie = new Reservation[nb];
        for (int i = 0; i < nb; i++) {
            copie[i] = reservations[i];
        }
        return copie;
    }

    @Override
    public int taille() {
        return nb;
    }
}
