package resalab;

import java.util.Scanner;

/**
 * Point de départ du programme : affiche le menu et lit les réponses au clavier.
 * Les règles ne sont pas ici, elles sont dans GestionReservations.
 */
public class Main {

    // "static" car main() est static : elle ne peut utiliser directement
    // que des attributs et des méthodes static.
    private static Scanner sc = new Scanner(System.in);
    private static GestionReservations gestion = new GestionReservations(new StockageTableau());

    public static void main(String[] args) {
        chargerDonnees();
        System.out.println("=== ResaLab - Réservation de salles et matériel ===");

        Utilisateur courant = connexion();   // l'utilisateur connecté
        int choix;

        // do...while : le menu s'affiche au moins une fois, jusqu'au choix 0
        do {
            afficherMenu(courant);
            choix = lireEntier("Votre choix : ");

            // Les choix 7 à 10 sont réservés à l'admin
            if (choix >= 7 && choix <= 10 && !courant.estAdmin()) {
                System.out.println("Action réservée à l'administrateur.");
            } else {
                // Sans "break", Java continuerait avec le case suivant
                switch (choix) {
                    case 1:
                        gestion.afficherRessources();
                        break;
                    case 2:
                        nouvelleReservation(courant);
                        break;
                    case 3:
                        gestion.afficherReservationsDe(courant);
                        break;
                    case 4:
                        annulerReservation(courant);
                        break;
                    case 5:
                        rechercherParRessource();
                        break;
                    case 6:
                        rechercherParCreneau();
                        break;
                    case 7:
                        gestion.afficherReservations();
                        break;
                    case 8:
                        traiterDemande(courant);
                        break;
                    case 9:
                        ajouterRessource();
                        break;
                    case 10:
                        declarerPanne();
                        break;
                    case 11:
                        courant = connexion();
                        break;
                    case 0:
                        System.out.println("Au revoir.");
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            }
        } while (choix != 0);
    }

    // ==================== Menu et connexion ====================

    private static void afficherMenu(Utilisateur u) {
        System.out.println();
        System.out.println("--- Connecté : " + u.getNom() + " (" + u.getRole() + ") ---");
        System.out.println("1. Lister les ressources");
        System.out.println("2. Nouvelle réservation");
        System.out.println("3. Mes réservations");
        System.out.println("4. Annuler une réservation");
        System.out.println("5. Rechercher par ressource");
        System.out.println("6. Rechercher par jour et heure");
        if (u.estAdmin()) {
            System.out.println("7. [Admin] Toutes les réservations");
            System.out.println("8. [Admin] Valider / refuser une demande");
            System.out.println("9. [Admin] Ajouter une ressource");
            System.out.println("10. [Admin] Déclarer un matériel en panne / réparé");
        }
        System.out.println("11. Changer d'utilisateur");
        System.out.println("0. Quitter");
    }

    /** Demande un id jusqu'à trouver un utilisateur qui existe. */
    private static Utilisateur connexion() {
        Utilisateur u = null;
        while (u == null) {
            System.out.println("\nUtilisateurs :");
            gestion.afficherUtilisateurs();
            int id = lireEntier("Id de l'utilisateur : ");
            u = gestion.trouverUtilisateur(id);
            if (u == null) {
                System.out.println("Utilisateur introuvable.");
            }
        }
        return u;
    }

    // ==================== Actions du menu ====================

    private static void nouvelleReservation(Utilisateur u) {
        gestion.afficherRessources();
        int id = lireEntier("Id de la ressource : ");
        Ressource r = gestion.trouverRessource(id);

        String jour = lireTexte("Jour (AAAA-MM-JJ) : ");
        int debut = lireEntier("Heure de début (8-18) : ");
        int fin = lireEntier("Heure de fin (8-18) : ");

        // L'effectif est demandé seulement pour une salle
        int effectif = 1;
        if (r instanceof Salle) {
            effectif = lireEntier("Effectif : ");
        }

        gestion.reserver(u, r, jour, debut, fin, effectif);
        System.out.println(gestion.getDernierMessage());   // succès ou raison du refus
    }

    private static void annulerReservation(Utilisateur u) {
        int id = lireEntier("Id de la réservation : ");
        Reservation r = gestion.trouverReservation(id);
        if (gestion.annuler(r, u)) {
            System.out.println("Réservation annulée.");
        } else {
            System.out.println("Annulation impossible.");
        }
    }

    private static void rechercherParRessource() {
        String nom = lireTexte("Nom de la ressource : ");
        gestion.rechercher(nom);
    }

    private static void rechercherParCreneau() {
        String jour = lireTexte("Jour (AAAA-MM-JJ) : ");
        int heure = lireEntier("Heure : ");
        gestion.rechercher(jour, heure);
    }

    private static void traiterDemande(Utilisateur admin) {
        gestion.afficherEnAttente();
        int id = lireEntier("Id de la réservation : ");
        Reservation r = gestion.trouverReservation(id);
        String reponse = lireTexte("Valider (V) ou Refuser (R) ? ");

        boolean reussi = false;   // reste false si la réponse n'est ni V ni R
        if (reponse.equalsIgnoreCase("V")) {
            reussi = gestion.valider(r, admin);
        } else if (reponse.equalsIgnoreCase("R")) {
            reussi = gestion.refuser(r, admin);
        }

        if (reussi) {
            System.out.println("Demande traitée.");
        } else {
            System.out.println("Opération impossible.");
        }
    }

    private static void ajouterRessource() {
        String choixType = lireTexte("Salle (S) ou Matériel (M) ? ");
        String nom = lireTexte("Nom : ");
        String localisation = lireTexte("Localisation : ");

        // Une variable de type Ressource peut contenir une Salle ou un Materiel
        Ressource r;
        if (choixType.equalsIgnoreCase("S")) {
            int capacite = lireEntier("Capacité : ");
            String type = lireTexte("Type (COURS, LABO_INFO, LABO_RESEAU, AMPHI) : ");
            r = new Salle(nom, localisation, capacite, type.toUpperCase());
        } else {
            String categorie = lireTexte("Catégorie (PC portable, Projecteur...) : ");
            String numeroSerie = lireTexte("Numéro de série : ");
            r = new Materiel(nom, localisation, categorie, numeroSerie);
        }

        if (gestion.ajouterRessource(r)) {
            System.out.println("Ressource ajoutée.");
        } else {
            System.out.println("Impossible d'ajouter.");
        }
    }

    /** Si le matériel marche, on le déclare en panne ; s'il est en panne, réparé. */
    private static void declarerPanne() {
        int id = lireEntier("Id du matériel : ");
        Ressource r = gestion.trouverRessource(id);

        if (r instanceof Materiel) {
            Materiel m = (Materiel) r;   // cast : pour utiliser les méthodes de Materiel
            if (m.isEnPanne()) {
                m.setEnPanne(false);
                System.out.println(m.getNom() + " réparé.");
            } else {
                m.setEnPanne(true);
                System.out.println(m.getNom() + " déclaré en panne.");
            }
        } else {
            System.out.println("Ce n'est pas un matériel.");
        }
    }

    // ==================== Lecture au clavier ====================

    /** Pose une question et recommence jusqu'à recevoir un nombre entier. */
    private static int lireEntier(String message) {
        System.out.print(message);
        while (!sc.hasNextInt()) {   // ce qui est tapé n'est pas un entier
            sc.nextLine();           // on jette la ligne
            System.out.print("Entrez un nombre : ");
        }
        int nombre = sc.nextInt();
        sc.nextLine();               // nextInt() laisse la fin de ligne : on la lit ici
        return nombre;
    }

    /** Pose une question et renvoie le texte tapé, sans espaces au début ni à la fin. */
    private static String lireTexte(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    // ==================== Données de démonstration ====================

    private static void chargerDonnees() {
        gestion.ajouterUtilisateur(new Utilisateur("Admin IGA", "admin@iga.ma", Utilisateur.ADMIN));
        gestion.ajouterUtilisateur(new Utilisateur("Pr Aissaoui", "aissaoui@iga.ma", Utilisateur.ENSEIGNANT));
        gestion.ajouterUtilisateur(new Utilisateur("Achraf ElBaz", "achraf@iga.ma", Utilisateur.ETUDIANT));
        gestion.ajouterUtilisateur(new Utilisateur("Mohammed ElBaz", "mohammed@iga.ma", Utilisateur.ETUDIANT));

        gestion.ajouterRessource(new Salle("B12", "Bâtiment B", 30));   // type COURS par défaut
        gestion.ajouterRessource(new Salle("Labo Info 1", "Bâtiment A", 20, Salle.LABO_INFO));
        gestion.ajouterRessource(new Salle("Labo Réseau", "Bâtiment A", 16, Salle.LABO_RESEAU));
        gestion.ajouterRessource(new Salle("Amphi 1", "Bâtiment C", 150, Salle.AMPHI));
        gestion.ajouterRessource(new Materiel("Projecteur Epson", "Magasin", "Projecteur", "EP-001"));
        gestion.ajouterRessource(new Materiel("Dell Latitude", "Magasin", "PC portable", "DL-042"));
    }
}
