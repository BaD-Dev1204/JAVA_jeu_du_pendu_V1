import java.io.File;
import java.util.Random;   // Permet de générer des nombres aléatoires
import java.util.Scanner;  // Permet de lire les entrées clavier
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Classe principale du programme.
 *
 * Ce programme implémente un jeu du pendu en console avec :
 * - plusieurs niveaux de difficulté
 * - un système de score sauvegardé dans un fichier
 * - un affichage ASCII du pendu
 * - un menu principal et un dashboard
 */
public class Main {

    // Nombre maximum de vies autorisées dans une partie
    private static final int NBR_MAX_LIFE = 6;

    /**
     * Méthode principale du programme.
     * Elle gère :
     * - le menu principal
     * - l'accès au dashboard
     * - le lancement d'une partie
     */
    public static void main(String[] args) {

        // Variables stockant les choix utilisateur dans les menus
        int userStartGameChoice;
        int userDashboardChoice;
        int userDifficultyChoice;

        // Chemins vers les fichiers contenant les mots et les scores
        String dataFilePath = "data/data.txt";
        String scoreFilePath = "data/score.txt";

        // Création du Scanner pour lire les entrées clavier
        try (Scanner scan = new Scanner(System.in)) {

            // Boucle principale du programme (menu principal)
            do {

                // Affiche le menu principal et récupère le choix utilisateur
                userStartGameChoice = displayMenu(scan, Main::displayPrincipalMenuText);

                switch (userStartGameChoice) {

                    case 0:
                        // L'utilisateur souhaite quitter le programme
                        System.out.println("Jeu arrêté !");
                        break;

                    case 1:

                        // Lecture du fichier contenant les scores
                        String[] scoreFileContent = readFile(scoreFilePath);

                        do {

                            // Affiche le menu du dashboard
                            userDashboardChoice = displayMenu(scan, Main::displayDashboardMainMenuText);

                            switch (userDashboardChoice) {

                                case 0:
                                    // Retour au menu principal
                                    break;

                                case 1:

                                    // Boucle permettant d'afficher les scores
                                    do {

                                        // Affiche les scores stockés dans le fichier
                                        displayScoreInDashboard(scoreFileContent);

                                        // Menu pour revenir en arrière
                                        userDashboardChoice = displayMenu(scan, Main::displayDashboardBackMenuText);

                                        switch (userDashboardChoice) {

                                            case 0:
                                                // Retour au menu précédent
                                                break;

                                            default:
                                                // Gestion d'une mauvaise entrée utilisateur
                                                System.out.println("Veuillez faire un choix valide !");
                                                break;
                                        }

                                    } while (userDashboardChoice != 0);

                                    break;

                                default:
                                    // Gestion d'un choix invalide
                                    System.out.println("Veuillez faire un choix valide !");
                                    break;
                            }

                        } while (userDashboardChoice != 0);

                        break;

                    case 2:

                        // Lecture du fichier contenant les mots possibles du jeu
                        String[] dataFileContent = readFile(dataFilePath);

                        do {

                            // Affiche le menu de sélection de difficulté
                            userDifficultyChoice = displayMenu(scan, Main::displayDifficultyMenuText);

                            switch (userDifficultyChoice) {

                                case 0:
                                    // Retour au menu principal
                                    break;

                                case 1:
                                    // Mode facile
                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, true, false, scoreFilePath);
                                    break;

                                case 2:
                                    // Mode moyen
                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, false, false, scoreFilePath);
                                    break;

                                case 3:
                                    // Mode difficile (avec limite de temps)
                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, false, true, scoreFilePath);
                                    break;

                                default:
                                    // Choix invalide
                                    System.out.println("Veuillez faire un choix de difficulté valide !");
                                    break;
                            }

                        } while (userDifficultyChoice != 0);

                        break;

                    default:
                        // Choix invalide dans le menu principal
                        System.out.println("Veuillez faire un choix valide !");
                        break;
                }

            } while (userStartGameChoice != 0);

        } // Fermeture automatique du Scanner

    }

    /**
     * Efface l'affichage de la console pour rendre l'interface plus lisible.
     */
    private static void clearConsole() {

        // Code ANSI permettant d'effacer la console
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /**
     * Affiche le titre du jeu.
     */
    private static void displayGameTitle() {
        clearConsole();

        System.out.println(" ");
        System.out.println("Le jeu du pendu :");
        System.out.println("---------------------");
        System.out.println(" ");
        System.out.println(" ");
    }

    /**
     * Affiche le dessin du pendu en fonction du nombre de vies utilisées.
     */
    private static void displayGameCharacter(int usedLifeNbr) {

        displayGameTitle();

        System.out.println("         ____________         ");
        System.out.println("        ||           |        ");
        System.out.println("        ||           |        ");

        // Tête
        if (usedLifeNbr >= 1)
            System.out.println("        ||           0        ");
        else
            System.out.println("        ||                    ");

        // Corps et bras
        if (usedLifeNbr == 2)
            System.out.println("        ||           |        ");
        else if (usedLifeNbr == 3)
            System.out.println("        ||          /|        ");
        else if (usedLifeNbr >= 4)
            System.out.println("        ||          /|\\       ");
        else
            System.out.println("        ||                    ");

        // Jambes
        if (usedLifeNbr == 5)
            System.out.println("        ||          /         ");
        else if (usedLifeNbr >= 6)
            System.out.println("        ||          / \\       ");
        else
            System.out.println("        ||                    ");

        System.out.println("        ||                    ");
        System.out.println("        ||                    ");
        System.out.println("       /||\\                   ");
        System.out.println("==============================");
    }

    /**
     * Affiche le mot secret en montrant uniquement les lettres trouvées.
     */
    private static void displayGameWordAfterGoodLetter(String secretWord, boolean[] foundLetters) {

        for (int i = 0; i < secretWord.length(); i++) {

            if (foundLetters[i]) {
                // Lettre trouvée
                System.out.print(secretWord.charAt(i) + " ");
            } else {
                // Lettre cachée
                System.out.print("_ ");
            }
        }

        System.out.println();
    }

    /**
     * Menu principal du dashboard.
     */
    private static void displayDashboardMainMenuText() {

        displayGameTitle();

        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Revenir en arrière");
        System.out.println("1 : Afficher le DashBoard");
    }

    /**
     * Menu permettant de revenir en arrière depuis le dashboard.
     */
    private static void displayDashboardBackMenuText() {

        displayGameTitle();

        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Revenir en arrière");
    }

    /**
     * Affiche le menu principal du jeu.
     */
    private static void displayPrincipalMenuText() {

        displayGameTitle();

        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Arrêter le jeu");
        System.out.println("1 : Afficher le DashBoard");
        System.out.println("2 : Démarrer une partie");
    }

    /**
     * Affiche le menu de sélection de difficulté.
     */
    private static void displayDifficultyMenuText() {

        displayGameTitle();

        System.err.println("Veuillez faire un choix parmis les difficultés suivantes : ");
        System.out.println("0 : Revenir en arrière");
        System.out.println("1 : Facile");
        System.out.println("2 : Moyenne");
        System.out.println("3 : Difficile");
    }

    /**
     * Affiche un menu et vérifie que l'utilisateur entre un entier valide.
     */
    private static int displayMenu(Scanner scan, Runnable displayMenu) {

        while (true) {

            clearConsole();

            // Affiche le menu passé en paramètre
            displayMenu.run();

            // Vérifie si l'utilisateur entre un entier
            if (!scan.hasNextInt()) {

                System.out.println("On a dit de mettre un entier !");
                scan.next();
                continue;
            }

            return scan.nextInt();
        }
    }

    /**
     * Affiche les scores présents dans le fichier score.
     */
    private static void displayScoreInDashboard(String[] scoreFileContent){

        for (int i = 0; i < scoreFileContent.length; i++) {
            System.out.println(scoreFileContent[i]);
        }
    }

    /**
     * Lit un fichier texte et retourne son contenu sous forme de tableau de lignes.
     */
    private static String[] readFile(String filePath) {

        String[] fileContent = new String[0];

        try (Scanner scanFile = new Scanner(new File(filePath))) {

            int lineNBR = 0;

            while (scanFile.hasNextLine()) {
                scanFile.nextLine();
                lineNBR++;
            }

            fileContent = new String[lineNBR];

            try (Scanner scanFile2 = new Scanner(new File(filePath))) {

                for (int i = 0; i < fileContent.length; i++) {
                    fileContent[i] = scanFile2.nextLine();
                }

            } catch (Exception e) {

                System.out.println("Impossible d'accéder au fichier : " + e.getMessage());

            }

        } catch (Exception e) {

            System.out.println("Impossible d'accéder au fichier : " + e.getMessage());

        }

        return fileContent;
    }

    /**
     * Écrit le résultat d'une partie dans le fichier de score.
     */
    private static void writeScoreFile(String scoreFilePath, String difficulty, boolean isSuccess,
                                  int usedLifeNbr, int maxLifeNbr, int usedTimeSec) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(scoreFilePath, true))) {

            String isSuccessString;

            if (isSuccess) {
                isSuccessString = "Victoire !";
            } else {
                isSuccessString = "Défaite !";
            }

            writer.println(
                    "Difficulté : " + difficulty +
                            " | "+ isSuccessString +
                            " | Vies utilisées : " + usedLifeNbr + "/" + maxLifeNbr +
                            " | Temps : " + usedTimeSec + "s sur 60s"
            );

        } catch (IOException e) {

            System.out.println("Erreur d'écriture : " + e.getMessage());
        }
    }

    /**
     * Lance une partie du jeu du pendu.
     */
    private static void lunchGame(int nbrLife, Scanner scan, String[] wordList,
                                  boolean withUsedLettersListPositives, boolean withTime, String scoreFilePath) {

        int usedLifeCount = 0;
        long elapsedTime = 0;

        String actualDifficulty = "Inconnue";

        // Détermine la difficulté actuelle
        if (withUsedLettersListPositives && !withTime) {
            actualDifficulty = "Facile";
        } else if (!withUsedLettersListPositives && !withTime) {
            actualDifficulty = "Moyenne";
        } else if (!withUsedLettersListPositives && withTime) {
            actualDifficulty = "Difficile";
        }

        // Choix aléatoire du mot secret
        Random random = new Random();
        int randomInt = random.nextInt(wordList.length);
        String secretWord = wordList[randomInt].toUpperCase();

        // Tableau indiquant quelles lettres ont été trouvées
        boolean[] foundLetters = new boolean[secretWord.length()];

        // Stocke les lettres déjà utilisées
        String usedLetters = "";

        long startTime = System.currentTimeMillis();

        // Boucle principale du jeu
        while (usedLifeCount < nbrLife) {

            if (withTime) {

                elapsedTime = System.currentTimeMillis() - startTime;
                long timeLimit = 60 * 1000;

                if (elapsedTime > timeLimit) {

                    displayGameCharacter(usedLifeCount);

                    System.out.println("Temps écoulé ! Vous n'avez pas trouvé le mot : " + secretWord);

                    writeScoreFile(scoreFilePath, actualDifficulty, false, usedLifeCount, nbrLife, 60);

                    return;
                }

                System.out.println("Temps restant : " + (timeLimit - elapsedTime) / 1000 + " secondes");
            }

            displayGameCharacter(usedLifeCount);

            displayGameWordAfterGoodLetter(secretWord, foundLetters);

            if (withUsedLettersListPositives) {
                System.out.println("Lettres déjà utilisées : " + usedLetters);
            }

            // Demande à l'utilisateur d'entrer une lettre
            System.out.print("Entrez une lettre : ");

            char userLetterChoice = scan.next().toUpperCase().charAt(0);

            // Vérifie si la lettre a déjà été utilisée
            if (withUsedLettersListPositives && usedLetters.indexOf(userLetterChoice) != -1) {

                System.out.println("Vous avez déjà utilisé cette lettre !");
                continue;
            }

            usedLetters += userLetterChoice + " ";

            boolean isCorrect = false;

            // Vérifie si la lettre est dans le mot
            for (int i = 0; i < secretWord.length(); i++) {

                if (secretWord.charAt(i) == userLetterChoice) {

                    foundLetters[i] = true;
                    isCorrect = true;
                }
            }

            // Si la lettre n'est pas dans le mot, on perd une vie
            if (!isCorrect) {

                usedLifeCount++;

                System.out.println("Mauvaise lettre ! Vies restantes : " + (nbrLife - usedLifeCount));
            }

            // Vérifie si toutes les lettres ont été trouvées
            boolean allFound = true;

            for (boolean b : foundLetters) {

                if (!b) {
                    allFound = false;
                    break;
                }
            }

            // Si le mot est entièrement trouvé
            if (allFound) {

                elapsedTime = System.currentTimeMillis() - startTime;

                int usedTime = (int)(elapsedTime / 1000);

                displayGameWordAfterGoodLetter(secretWord, foundLetters);

                System.out.println("Félicitations ! Vous avez trouvé le mot : " + secretWord);

                writeScoreFile(scoreFilePath, actualDifficulty, true, usedLifeCount, nbrLife, usedTime);

                return;
            }
        }

        // Cas où le joueur a perdu
        int usedTime = (int)((System.currentTimeMillis() - startTime) / 1000);

        writeScoreFile(scoreFilePath, actualDifficulty, false, usedLifeCount, nbrLife, usedTime);

        displayGameCharacter(usedLifeCount);

        System.out.println("C'est perdu ! Le mot était : " + secretWord);
    }
}