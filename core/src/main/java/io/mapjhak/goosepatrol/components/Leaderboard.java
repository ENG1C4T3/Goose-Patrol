package io.mapjhak.goosepatrol.components;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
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
        while (!addedScore && i < 5) {
            if (newScore > scores[i]) {
                newScores[i] = newScore;
                newNames[i] = newName;
                addedScore = true;
            }
            i++;
        }
        if (addedScore) {
            while (i < 5) {
                newScores[i] = scores[i-1];
                newNames[i] = names[i-1];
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
            int lineNumber = 0;
            while ((lineNumber < 5) && fileReader.hasNextLine()) {
                String name = fileReader.next();
                names[lineNumber] = name;

                int score = fileReader.nextInt();
                scores[lineNumber] = score;

                lineNumber += 1;
                fileReader.nextLine();
            }
        } catch (FileNotFoundException e) {
            deleteLeaderboardData();
        }
    }

    // Write entries to file
    private void saveLeaderboardData() {
        try (FileWriter fileWriter = new FileWriter(leaderboardFile, false)) {
            for (int i = 0; i < 5; i++) {
                fileWriter.write(names[i] + " " + scores[i] + "\n");
            }
        } catch (IOException e) {
            System.out.println("An error occurred when writing to leaderboard file");
        }
    }

    public String newEntry(String newName, int newScore) {
        if (newName.contains(" ") | newName.isEmpty() | Arrays.asList(names).contains(newName)) {
            return "Invalid Name!";
        }
        else {
            addEntry(newName, newScore);
            saveLeaderboardData();
            return "";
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

    // DEBUG METHOD -- prints scores to console
    public void printLeaderboard() {
        System.out.println("LEADERBOARD:");
        for (int i = 0; i < 5; i++) {
            System.out.println((i+1) + ": " + names[i] + " " + scores[i]);
        }
    }

    // Getters and setters

    public int[] getScores() {return scores;}
    public void setScores(int[] newScores) {scores = newScores;}

    public String[] getNames() {return names;}
    public void setNames(String[] newNames) {names = newNames;}
}
