package resalab;

/**
 * Une INTERFACE dit CE QUE l'on peut faire, sans dire COMMENT.
 * Le "comment" est écrit dans une classe qui l'implémente : StockageTableau.
 *
 * Avantage : on pourrait plus tard stocker les réservations autrement
 * sans modifier la classe GestionReservations.
 */
public interface StockageReservations {

    /** Ajoute une réservation. Renvoie false si c'est impossible. */
    boolean ajouter(Reservation r);

    /** Renvoie la réservation qui a cet id, ou null si elle n'existe pas. */
    Reservation trouver(int id);

    /** Renvoie toutes les réservations. */
    Reservation[] lister();

    /** Renvoie le nombre de réservations. */
    int taille();
}
