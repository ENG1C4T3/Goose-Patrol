package io.mapjhak.goosepatrol.components;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;

public class Leaderboard {
    private String[] names = {"--", "--", "--", "--", "--"};
    private int[] scores = {0, 0, 0, 0, 0};
    private final String leaderboardFile;

    public Leaderboard(String filename) {
        leaderboardFile = filename;
        readFile(filename);
    }

    // METHOD: Write new entry for leaderboard file
    private void addEntry(String newName, int newScore) {
        String[] newNames = names.clone();
        int[] newScores = scores.clone();
        boolean addedScore = false;
        int i = 0;
        // If the name is already on the list and the score is higher than before,
        // replace it with the higher score
        if (Arrays.asList(names).contains(newName)) {
            while (i < 5) {
                if (Objects.equals(names[i], newName)) {
                    if (newScore > scores[i]) {
                        System.out.println("Updating name: " + newName);
                        names[i] = newName;
                        scores[i] = newScore;
                        selectionSort();
                        printLeaderboard();
                    }
                    return;
                }
                i++;
            }
        }
        // Replace the first lower score on the board
        while (!addedScore && i < 5) {
            if (newScore > scores[i]) {
                newScores[i] = newScore;
                newNames[i] = newName;
                addedScore = true;
            }
            i++;
        }
        // Shift all other scores down if a new score was added
        if (addedScore) {
            while (i < 5) {
                newScores[i] = scores[i - 1];
                newNames[i] = names[i - 1];
                i++;
            }
        }
        setNames(newNames);
        setScores(newScores);
    }

    // Reads the first 5 names and scores from the given file
    private void readFile(String filename) {
        File leaderboardFile = new File(filename);

        try (Scanner fileReader = new Scanner(leaderboardFile)) {
            int entryNumber = 0;
            while ((entryNumber < 5) && fileReader.hasNextLine()) {
                String name = fileReader.nextLine();
                names[entryNumber] = name;

                int score = Integer.parseInt(fileReader.nextLine());
                scores[entryNumber] = score;

                entryNumber += 1;
            }
        } catch (FileNotFoundException e) {
            deleteLeaderboardData();
        }
    }

    // Write entries to file
    private void saveLeaderboardData() {
        try (FileWriter fileWriter = new FileWriter(leaderboardFile, false)) {
            for (int i = 0; i < 5; i++) {
                fileWriter.write(names[i] + "\n" + scores[i] + "\n");
            }
        } catch (IOException e) {
            System.out.println("An error occurred when writing to leaderboard file");
        }
    }

    public String newEntry(String newName, int newScore) {
        if (newName.isEmpty()) {
            return "Name can't be empty!";
        } else {
            addEntry(newName, newScore);
            saveLeaderboardData();
            return "Enter name:";
        }

    }

    // Overwrites the current file with blank scores (if there is one)
    public void deleteLeaderboardData() {
        try (FileWriter fileWriter = new FileWriter(leaderboardFile, false)) {
            String[] clearedNames = {"--", "--", "--", "--", "--"};
            int[] clearedScores = {0, 0, 0, 0, 0};
            setNames(clearedNames);
            setScores(clearedScores);
            saveLeaderboardData();
        } catch (IOException e) {
            System.out.println("An error occurred when clearing leaderboard file");
        }
    }

    // Sorts names and scores by score
    private void selectionSort() {
        printLeaderboard();
        for (int i = 0; i < 5; i++) {
            int key = scores[i];
            String keyName = names[i];
            int j = i - 1;
            while (j >= 0 && scores[j] < key) {
                scores[j + 1] = scores[j];
                names[j + 1] = names[j];
                j--;
            }
            scores[j + 1] = key;
            names[j + 1] = keyName;
        }
    }

    // DEBUG METHOD -- prints scores to console
    public void printLeaderboard() {
        System.out.println("LEADERBOARD:");
        for (int i = 0; i < 5; i++) {
            System.out.println((i + 1) + ": " + names[i] + " " + scores[i]);
        }
    }

    // Getters and setters

    public int[] getScores() {
        return scores;
    }
    public void setScores(int[] newScores) {
        scores = newScores;
    }

    public String[] getNames() {
        return names;
    }
    public void setNames(String[] newNames) {
        names = newNames;
    }
}
