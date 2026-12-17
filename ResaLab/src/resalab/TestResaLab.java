package resalab;

/**
 * Tests écrits à la main : chaque test affiche OK ou ERREUR.
 * L'ordre compte : une réservation créée au début sert aux tests suivants.
 */
public class TestResaLab {

    private static int ok = 0;
    private static int erreurs = 0;

    /** Le test est réussi si la condition est vraie. */
    private static void verifier(String nom, boolean condition) {
        if (condition) {
            ok++;
            System.out.println("OK      " + nom);
        } else {
            erreurs++;
            System.out.println("ERREUR  " + nom);
        }
    }

    public static void main(String[] args) {
        // ----- Préparation : on crée les objets utiles aux tests -----
        GestionReservations g = new GestionReservations(new StockageTableau());
        Utilisateur admin = new Utilisateur("Admin", "a@iga.ma", Utilisateur.ADMIN);
        Utilisateur prof = new Utilisateur("Prof", "p@iga.ma", Utilisateur.ENSEIGNANT);
        Utilisateur etu = new Utilisateur("Etu", "e@iga.ma", Utilisateur.ETUDIANT);
        Utilisateur etu2 = new Utilisateur("Etu2", "e2@iga.ma", Utilisateur.ETUDIANT);
        Salle b12 = new Salle("B12", "B", 30);
        Salle amphi = new Salle("Amphi", "C", 150, Salle.AMPHI);
        Materiel proj = new Materiel("Projecteur", "Magasin", "Projecteur", "EP-1");
        g.ajouterRessource(b12);
        g.ajouterRessource(amphi);
        g.ajouterRessource(proj);

        // ----- Jour et créneau -----
        // "!" veut dire "non" : on vérifie que la méthode renvoie bien false
        verifier("jour valide", g.jourValide("2026-12-15"));
        verifier("jour invalide (format)", !g.jourValide("15/12/2026"));
        verifier("jour invalide (mois 13)", !g.jourValide("2026-13-01"));
        verifier("créneau valide 10-12", g.creneauValide(10, 12));
        verifier("créneau refusé avant 8h", !g.creneauValide(7, 9));
        verifier("créneau refusé > 4h", !g.creneauValide(8, 13));
        verifier("créneau refusé début >= fin", !g.creneauValide(12, 12));

        // ----- Réserver une salle -----
        verifier("prof réserve B12 10-12", g.reserver(prof, b12, "2026-12-15", 10, 12, 25));
        Reservation rProf = trouverResa(g, "B12", 10);
        verifier("réservation prof validée directement",
                rProf != null && rProf.getStatut().equals(Reservation.VALIDEE));
        verifier("chevauchement refusé 11-13", !g.reserver(etu, b12, "2026-12-15", 11, 13, 10));
        verifier("créneau collé 12-14 accepté", g.reserver(etu, b12, "2026-12-15", 12, 14, 10));
        verifier("effectif trop grand refusé", !g.reserver(prof, b12, "2026-12-16", 8, 10, 40));
        verifier("étudiant ne réserve pas un amphi", !g.reserver(etu, amphi, "2026-12-15", 8, 10, 50));
        verifier("prof réserve l'amphi", g.reserver(prof, amphi, "2026-12-15", 8, 10, 120));

        // ----- Matériel en panne -----
        proj.setEnPanne(true);
        verifier("matériel en panne refusé", !g.reserver(etu, proj, "2026-12-15", 8, 9, 1));
        proj.setEnPanne(false);
        verifier("matériel réparé accepté", g.reserver(etu, proj, "2026-12-15", 8, 9, 1));

        // ----- Valider et annuler -----
        Reservation r = trouverResa(g, "B12", 12);
        verifier("demande étudiant en attente", r != null && r.getStatut().equals(Reservation.EN_ATTENTE));
        verifier("étudiant ne peut pas valider", !g.valider(r, etu));
        verifier("admin valide", g.valider(r, admin) && r.getStatut().equals(Reservation.VALIDEE));
        verifier("autre étudiant ne peut pas annuler", !g.annuler(r, etu2));
        verifier("le demandeur annule", g.annuler(r, etu) && r.getStatut().equals(Reservation.ANNULEE));
        verifier("créneau libéré après annulation", g.reserver(etu2, b12, "2026-12-15", 12, 14, 10));

        System.out.println("\n" + ok + " OK, " + erreurs + " ERREUR(S)");
    }

    /** Retrouve une réservation par nom de ressource et heure de début (null si absente). */
    private static Reservation trouverResa(GestionReservations g, String nom, int debut) {
        for (int id = 1; id <= 50; id++) {
            Reservation r = g.trouverReservation(id);
            if (r != null && r.getRessource().getNom().equals(nom) && r.getHeureDebut() == debut) {
                return r;
            }
        }
        return null;
    }
}
