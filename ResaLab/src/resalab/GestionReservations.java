package resalab;

/**
 * Le "cerveau" de l'application : cette classe contient les listes
 * (ressources, utilisateurs, réservations) et applique les règles.
 *
 * Plan du fichier :
 *   1. Ressources et utilisateurs
 *   2. Règles à respecter
 *   3. Réserver, valider, refuser, annuler
 *   4. Rechercher et afficher les réservations
 */
public class GestionReservations {

    public static final int HEURE_MIN = 8;      // ouverture
    public static final int HEURE_MAX = 18;     // fermeture
    public static final int DUREE_MAX = 4;      // durée maximum, en heures
    public static final int MAX_RESSOURCES = 50;
    public static final int MAX_UTILISATEURS = 50;

    // Le type est l'interface : cette classe ne sait pas comment c'est stocké
    private StockageReservations stockage;

    // Un tableau + un compteur de cases remplies (comme dans StockageTableau)
    private Ressource[] ressources = new Ressource[MAX_RESSOURCES];
    private int nbRessources = 0;

    private Utilisateur[] utilisateurs = new Utilisateur[MAX_UTILISATEURS];
    private int nbUtilisateurs = 0;

    // Explique le résultat du dernier appel à reserver()
    private String dernierMessage = "";

    public GestionReservations(StockageReservations stockage) {
        this.stockage = stockage;
    }

    public String getDernierMessage() { return dernierMessage; }

    // ==================== 1. Ressources et utilisateurs ====================

    public boolean ajouterRessource(Ressource r) {
        if (r == null || nbRessources >= MAX_RESSOURCES) {
            return false;
        }
        ressources[nbRessources] = r;
        nbRessources++;
        return true;
    }

    public boolean ajouterUtilisateur(Utilisateur u) {
        if (u == null || nbUtilisateurs >= MAX_UTILISATEURS) {
            return false;
        }
        utilisateurs[nbUtilisateurs] = u;
        nbUtilisateurs++;
        return true;
    }

    /** Renvoie la ressource qui a cet id, ou null si elle n'existe pas. */
    public Ressource trouverRessource(int id) {
        for (int i = 0; i < nbRessources; i++) {
            if (ressources[i].getId() == id) {
                return ressources[i];
            }
        }
        return null;
    }

    /** Renvoie l'utilisateur qui a cet id, ou null s'il n'existe pas. */
    public Utilisateur trouverUtilisateur(int id) {
        for (int i = 0; i < nbUtilisateurs; i++) {
            if (utilisateurs[i].getId() == id) {
                return utilisateurs[i];
            }
        }
        return null;
    }

    public void afficherRessources() {
        if (nbRessources == 0) {
            System.out.println("Aucune ressource.");
        }
        for (int i = 0; i < nbRessources; i++) {
            // POLYMORPHISME : Java appelle afficher() de Salle ou de Materiel,
            // selon l'objet qui se trouve dans la case.
            ressources[i].afficher();
        }
    }

    public void afficherUtilisateurs() {
        for (int i = 0; i < nbUtilisateurs; i++) {
            utilisateurs[i].afficher();
        }
    }

    // ==================== 2. Règles à respecter ====================

    /**
     * Vérifie que le jour est écrit sous la forme AAAA-MM-JJ.
     * Caractères :  2 0 2 6 - 1 2 - 1 5
     * Indices    :  0 1 2 3 4 5 6 7 8 9
     * Version simple : on accepte les jours 1 à 31 pour tous les mois.
     */
    public boolean jourValide(String jour) {
        if (jour == null || jour.length() != 10) {
            return false;
        }

        // On vérifie les caractères un par un
        for (int i = 0; i < 10; i++) {
            char c = jour.charAt(i);
            if (i == 4 || i == 7) {
                if (c != '-') {                 // ici il faut un tiret
                    return false;
                }
            } else if (c < '0' || c > '9') {    // ailleurs il faut un chiffre
                return false;
            }
        }

        // substring(5, 7) prend les caractères 5 et 6 ; parseInt les change en nombre
        int numeroMois = Integer.parseInt(jour.substring(5, 7));
        int numeroJour = Integer.parseInt(jour.substring(8, 10));

        boolean moisCorrect = numeroMois >= 1 && numeroMois <= 12;
        boolean jourCorrect = numeroJour >= 1 && numeroJour <= 31;
        return moisCorrect && jourCorrect;
    }

    /** Vérifie les heures : entre 8h et 18h, début avant fin, 4h maximum. */
    public boolean creneauValide(int debut, int fin) {
        boolean heuresOuverture = debut >= HEURE_MIN && fin <= HEURE_MAX;
        boolean bonOrdre = debut < fin;
        boolean dureeCorrecte = fin - debut <= DUREE_MAX;
        return heuresOuverture && bonOrdre && dureeCorrecte;
    }

    /** Renvoie true si aucune réservation active ne gêne la demande. */
    public boolean estLibre(Reservation demande) {
        Reservation[] toutes = stockage.lister();
        for (int i = 0; i < toutes.length; i++) {
            if (toutes[i].estActive() && toutes[i].chevauche(demande)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Vérifie les règles une par une.
     * Renvoie le message de la première erreur, ou "" si tout est correct.
     */
    private String chercherErreur(Utilisateur u, Ressource r, String jour,
                                  int debut, int fin, int effectif) {
        if (u == null || r == null) {
            return "Utilisateur ou ressource introuvable.";
        }
        if (!jourValide(jour)) {
            return "Jour invalide (format AAAA-MM-JJ).";
        }
        if (!creneauValide(debut, fin)) {
            return "Créneau invalide (entre " + HEURE_MIN + "h et " + HEURE_MAX + "h, "
                    + DUREE_MAX + "h max).";
        }
        if (!r.estReservablePar(u)) {
            return "Ressource non réservable par cet utilisateur.";
        }
        // Seule une Salle a une capacité : on teste le type avec instanceof,
        // puis on convertit (cast) pour pouvoir appeler getCapacite().
        if (r instanceof Salle) {
            Salle salle = (Salle) r;
            if (effectif > salle.getCapacite()) {
                return "Salle trop petite pour l'effectif.";
            }
        }
        return "";
    }

    // ==================== 3. Réserver, valider, refuser, annuler ====================

    /**
     * Crée une réservation si toutes les règles sont respectées.
     * Renvoie true si c'est réussi. Le détail est dans getDernierMessage().
     */
    public boolean reserver(Utilisateur u, Ressource r, String jour, int debut, int fin, int effectif) {
        // Étape 1 : vérifier les règles
        String erreur = chercherErreur(u, r, jour, debut, fin, effectif);
        if (!erreur.equals("")) {
            dernierMessage = erreur;
            return false;
        }

        // Étape 2 : vérifier que le créneau est libre
        Reservation demande = new Reservation(u, r, jour, debut, fin, effectif);
        if (!estLibre(demande)) {
            dernierMessage = "Créneau déjà occupé.";
            return false;
        }

        // Étape 3 : un étudiant reste EN_ATTENTE, les autres sont validés directement
        if (!u.getRole().equals(Utilisateur.ETUDIANT)) {
            demande.setStatut(Reservation.VALIDEE);
        }

        // Étape 4 : enregistrer
        if (!stockage.ajouter(demande)) {
            dernierMessage = "Stockage plein.";
            return false;
        }
        dernierMessage = "Réservation #" + demande.getId() + " créée (" + demande.getStatut() + ").";
        return true;
    }

    /** Seul un admin peut traiter une demande, et elle doit être EN_ATTENTE. */
    private boolean peutTraiter(Reservation r, Utilisateur u) {
        if (r == null || u == null) {
            return false;
        }
        return u.estAdmin() && r.getStatut().equals(Reservation.EN_ATTENTE);
    }

    // r est un objet passé en paramètre : setStatut() modifie la vraie réservation,
    // pas une copie.
    public boolean valider(Reservation r, Utilisateur admin) {
        if (!peutTraiter(r, admin)) {
            return false;
        }
        r.setStatut(Reservation.VALIDEE);
        return true;
    }

    public boolean refuser(Reservation r, Utilisateur admin) {
        if (!peutTraiter(r, admin)) {
            return false;
        }
        r.setStatut(Reservation.REFUSEE);
        return true;
    }

    /** Seul le demandeur ou un admin peut annuler une réservation active. */
    public boolean annuler(Reservation r, Utilisateur u) {
        if (r == null || u == null || !r.estActive()) {
            return false;
        }
        boolean estDemandeur = r.getUtilisateur().getId() == u.getId();
        if (!estDemandeur && !u.estAdmin()) {
            return false;
        }
        r.setStatut(Reservation.ANNULEE);
        return true;
    }

    // ==================== 4. Rechercher et afficher ====================

    public Reservation trouverReservation(int id) {
        return stockage.trouver(id);
    }

    // Les méthodes ci-dessous suivent presque toutes le même modèle :
    //   - parcourir toutes les réservations ;
    //   - afficher et compter celles qui correspondent ;
    //   - si le compteur reste à 0, afficher un message.

    // SURCHARGE : deux méthodes rechercher() avec des paramètres différents.
    // Java choisit la bonne selon ce qu'on lui donne.

    /** Recherche 1 : par nom de ressource (sans tenir compte des majuscules). */
    public void rechercher(String nomRessource) {
        Reservation[] toutes = stockage.lister();
        int trouves = 0;
        for (int i = 0; i < toutes.length; i++) {
            if (toutes[i].getRessource().getNom().equalsIgnoreCase(nomRessource)) {
                toutes[i].afficher();
                trouves++;
            }
        }
        if (trouves == 0) {
            System.out.println("Aucune réservation pour " + nomRessource + ".");
        }
    }

    /** Recherche 2 : par jour et heure. */
    public void rechercher(String jour, int heure) {
        Reservation[] toutes = stockage.lister();
        int trouves = 0;
        for (int i = 0; i < toutes.length; i++) {
            Reservation r = toutes[i];
            boolean memeJour = r.getJour().equals(jour);
            // L'heure de fin n'est pas comprise : 10h-12h occupe 10h et 11h
            boolean heureOccupee = heure >= r.getHeureDebut() && heure < r.getHeureFin();
            if (memeJour && heureOccupee) {
                r.afficher();
                trouves++;
            }
        }
        if (trouves == 0) {
            System.out.println("Rien de réservé le " + jour + " à " + heure + "h.");
        }
    }

    public void afficherReservations() {
        Reservation[] toutes = stockage.lister();
        if (toutes.length == 0) {
            System.out.println("Aucune réservation.");
        }
        for (int i = 0; i < toutes.length; i++) {
            toutes[i].afficher();
        }
    }

    public void afficherReservationsDe(Utilisateur u) {
        Reservation[] toutes = stockage.lister();
        int trouves = 0;
        for (int i = 0; i < toutes.length; i++) {
            if (toutes[i].getUtilisateur().getId() == u.getId()) {
                toutes[i].afficher();
                trouves++;
            }
        }
        if (trouves == 0) {
            System.out.println("Aucune réservation.");
        }
    }

    public void afficherEnAttente() {
        Reservation[] toutes = stockage.lister();
        int trouves = 0;
        for (int i = 0; i < toutes.length; i++) {
            if (toutes[i].getStatut().equals(Reservation.EN_ATTENTE)) {
                toutes[i].afficher();
                trouves++;
            }
        }
        if (trouves == 0) {
            System.out.println("Aucune demande en attente.");
        }
    }
}
