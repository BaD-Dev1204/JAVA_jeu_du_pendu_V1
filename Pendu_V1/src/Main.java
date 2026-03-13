import java.io.File;
import java.util.Random;   // Permet de générer des nombres aléatoires
import java.util.Scanner;  // Permet de lire les entrées clavier//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    // Nombre de vies
    private static final int NBR_MAX_LIFE = 6;


    public static void main(String[] args) {

        // Variables pour stocker les choix utilisateur
        int userStartGameChoice;
        int userDashboardChoice;
        int userDifficultyChoice;


        String dataFilePath = "data/data.txt";
        String scoreFilePath = "data/score.txt";


        // Création du Scanner (lecture clavier)
        try (Scanner scan = new Scanner(System.in)) {

            // Boucle principale du programme (menu principal)
            do {

                // Affiche le menu principal + vérifie que l'utilisateur entre un entier
                userStartGameChoice = displayMenu(scan, Main::displayPrincipalMenuText);

                switch (userStartGameChoice) {

                    case 0:
                        // L'utilisateur veut quitter.
                        System.out.println("Jeu arrêté !");
                        break;

                    case 1:

                        String[] scoreFileContent = readFile(scoreFilePath);

                        do {

                            // Affiche le menu difficulté + vérifie entrée entière
                            userDashboardChoice = displayMenu(scan, Main::displayDashboardMainMenuText);

                            switch (userDashboardChoice) {

                                case 0:
                                    // Retour au menu principal
                                    break;

                                case 1:
                                    do {

                                        displayScoreInDashboard(scoreFileContent);

                                        // Affiche le menu difficulté + vérifie entrée entière
                                        userDashboardChoice = displayMenu(scan, Main::displayDashboardBackMenuText);

                                        switch (userDashboardChoice) {

                                            case 0:
                                                // Retour au menu principal
                                                break;

                                            default:
                                                // Si l'utilisateur entre un entier invalide
                                                System.out.println("Veuillez faire un choix valide !");
                                                break;
                                        }

                                    } while (userDashboardChoice != 0); // Tant qu'on ne revient pas en arrière
                                    break;

                                default:
                                    // Si l'utilisateur entre un entier invalide
                                    System.out.println("Veuillez faire un choix valide !");
                                    break;
                            }

                        } while (userDashboardChoice != 0); // Tant qu'on ne revient pas en arrière

                        break;
                    case 2:

                        // L'utilisateur veut démarrer une partie
                        //Le fichier contenant les données pour le bon fonctionnement du jeu est chargé
                        String[] dataFileContent = readFile(dataFilePath);

                        do {

                            // Affiche le menu difficulté + vérifie entrée entière
                            userDifficultyChoice = displayMenu(scan, Main::displayDifficultyMenuText);

                            switch (userDifficultyChoice) {

                                case 0:
                                    // Retour au menu principal
                                    break;

                                case 1:
                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, true, false, scoreFilePath);
                                    break;

                                case 2:

                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, false, false, scoreFilePath);

                                    break;

                                case 3:
                                    lunchGame(NBR_MAX_LIFE, scan, dataFileContent, false, true, scoreFilePath);

                                    break;

                                default:
                                    // Si l'utilisateur entre un entier invalide
                                    System.out.println("Veuillez faire un choix de difficulté valide !");
                                    break;
                            }

                        } while (userDifficultyChoice != 0); // Tant qu'on ne revient pas en arrière

                        break;
                    default:
                        // Si choix principal invalide
                        System.out.println("Veuillez faire un choix valide !");
                        break;
                }

            } while (userStartGameChoice != 0); // Tant que l'utilisateur ne quitte pas

        } // Fermeture automatique du Scanner

    }

    private static void clearConsole() {

        // Effacer pour Linux/Mac/Powershell Windows
        System.out.print("\033[H\033[2J");
        System.out.flush();

            /*
            //En dernier recours : spam de lignes
            for (int i = 0; i < 50; i++) System.out.println();
            */
    }

    private static void displayGameTitle() {
        clearConsole();
        // Affichage du titre
        System.out.println(" ");
        System.out.println("Le jeu du pendu :");
        System.out.println("---------------------");
        System.out.println(" ");
        System.out.println(" ");
    }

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

        // Corps + bras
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

    private static void displayGameWordAfterGoodLetter(String secretWord, boolean[] foundLetters) {
        for (int i = 0; i < secretWord.length(); i++) {
            if (foundLetters[i]) {
                System.out.print(secretWord.charAt(i) + " "); // lettre trouvée
            } else {
                System.out.print("_ "); // lettre cachée
            }
        }
        System.out.println();
    }

    private static void displayDashboardMainMenuText() {

        displayGameTitle();
        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Revenir en arrière");
        System.out.println("1 : Afficher le DashBoard");
    }

    private static void displayDashboardBackMenuText() {

        displayGameTitle();
        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Revenir en arrière");
    }

    private static void displayPrincipalMenuText() {

        displayGameTitle();
        System.err.println("Veuillez faire un choix parmis les propositions suivantes : ");
        System.out.println("0 : Arrêter le jeu");
        System.out.println("1 : Afficher le DashBoard");
        System.out.println("2 : Démarrer une partie");
    }

    private static void displayDifficultyMenuText() {
        displayGameTitle();
        System.err.println("Veuillez faire un choix parmis les difficultés suivantes : ");
        System.out.println("0 : Revenir en arrière");
        System.out.println("1 : Facile");
        System.out.println("2 : Moyenne");
        System.out.println("3 : Difficile");

    }

    private static int displayMenu(Scanner scan, Runnable displayMenu) {

        while (true) {

            clearConsole();

            // Appelle la méthode passée en paramètre (affiche le menu)
            displayMenu.run();

            // Vérifie si l'entrée est un entier
            if (!scan.hasNextInt()) {
                System.out.println("On a dit de mettre un entier !");
                scan.next(); // Supprime l'entrée incorrecte
                continue;    // Recommence la boucle
            }

            // Si c'est un entier, on le retourne
            return scan.nextInt();
        }
    }

    private static void displayScoreInDashboard(String[] scoreFileContent){

        for (int i = 0; i < scoreFileContent.length; i++) {
            System.out.println(scoreFileContent[i]);
        }
    }

    private static String[] readFile(String filePath) {
        String[] fileContent = new String[0]; // déclaration initiale
        try (Scanner scanFile = new Scanner(new File(filePath))) {
            int lineNBR = 0;
            while (scanFile.hasNextLine()) {
                String line = scanFile.nextLine();
                lineNBR++;
            }

            fileContent = new String[lineNBR];

            //  Ouvrir de nouveau le fichier pour remplir le tableau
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


    private static void writeScoreFile(String scoreFilePath, String difficulty, boolean isSuccess,
                                  int usedLifeNbr, int maxLifeNbr, int usedTimeSec) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(scoreFilePath, true))) {

            String isSuccesString = "Inconnu";
            if (isSuccess) {
                isSuccesString = "Victoire !";
            }else{
                isSuccesString = "Défaite !";
            }

            writer.println(
                    "Difficulté : " + difficulty +
                            " | "+ isSuccesString +
                            " | Vies utilisées : " + usedLifeNbr + "/" + maxLifeNbr +
                            " | Temps : " + usedTimeSec + "s sur 60s"
            );

        } catch (IOException e) {
            System.out.println("Erreur d'écriture : " + e.getMessage());
        }
    }



    private static void lunchGame(int nbrLife, Scanner scan, String[] wordList,
                                  boolean withUsedLettersListPositives, boolean withTime, String scoreFilePath) {

        int usedLifeCount = 0;
        long elapsedTime = 0;

        String actualDifficulty = "Inconnue";

        if (withUsedLettersListPositives && !withTime) {
            actualDifficulty = "Facile";
        } else if (!withUsedLettersListPositives && !withTime) {
            actualDifficulty = "Moyenne";
        } else if (!withUsedLettersListPositives && withTime) {
            actualDifficulty = "Difficile";
        }

        Random random = new Random();
        int randomInt = random.nextInt(wordList.length);
        String secretWord = wordList[randomInt].toUpperCase();

        boolean[] foundLetters = new boolean[secretWord.length()];
        String usedLetters = "";

        long startTime = System.currentTimeMillis();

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

            System.out.print("Entrez une lettre : ");
            char userLetterChoice = scan.next().toUpperCase().charAt(0);

            if (withUsedLettersListPositives && usedLetters.indexOf(userLetterChoice) != -1) {
                System.out.println("Vous avez déjà utilisé cette lettre !");
                continue;
            }

            usedLetters += userLetterChoice + " ";

            boolean isCorrect = false;

            for (int i = 0; i < secretWord.length(); i++) {
                if (secretWord.charAt(i) == userLetterChoice) {
                    foundLetters[i] = true;
                    isCorrect = true;
                }
            }

            if (!isCorrect) {
                usedLifeCount++;
                System.out.println("Mauvaise lettre ! Vies restantes : " + (nbrLife - usedLifeCount));
            }

            boolean allFound = true;
            for (boolean b : foundLetters) {
                if (!b) {
                    allFound = false;
                    break;
                }
            }

            if (allFound) {
                elapsedTime = System.currentTimeMillis() - startTime;
                int usedTime = (int)(elapsedTime / 1000);

                displayGameWordAfterGoodLetter(secretWord, foundLetters);
                System.out.println("Félicitations ! Vous avez trouvé le mot : " + secretWord);

                writeScoreFile(scoreFilePath, actualDifficulty, true, usedLifeCount, nbrLife, usedTime);
                return;
            }
        }

        int usedTime = (int)((System.currentTimeMillis() - startTime) / 1000);
        writeScoreFile(scoreFilePath, actualDifficulty, false, usedLifeCount, nbrLife, usedTime);

        displayGameCharacter(usedLifeCount);
        System.out.println("C'est perdu ! Le mot était : " + secretWord);
    }
}

