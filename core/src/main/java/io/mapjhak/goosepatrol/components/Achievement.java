package io.mapjhak.goosepatrol.components;

import java.util.Objects;

/**
 * This class stores data about an individual achievement such as:
 * - Name (Identifies the achievement in the code)
 * - Title (How the achievement shows in game)
 * - Description (Describes how to get the achievement)
 * - Rank (either gold, silver or bronze, depending on how hard it is to get)
 * - Score (The score increase for getting the achievement, -1 means no score added)
 * - Multiplier (The score multiplier for getting the achievement, normally 1)
 * - If this achievement has been unlocked before
 * - If this achievement has been got this game
 */
public class Achievement {
        String name, title, description;
        int rank, score, multiplier;
        /*
        This is a string because some genius making the
        Class to JSON conversion in LibGDX decided to make it
        so that any variables set to false or 0 get
        ignored entirely.
         */
        String unlocked;
        boolean gotThisGame;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }

        public int getScore() {
        return score;
    }

        public void setScore(int score) {
        this.score = score;
    }

        public int getMultiplier() {
        return multiplier;
    }

        public void setMultiplier(int multiplier) {
        this.multiplier = multiplier;
    }

        public boolean isUnlocked() {
            return Objects.equals(unlocked, "yes");
        }

        public void setUnlocked(String s) { this.unlocked = s; }

        public boolean wasGotThisGame() { return gotThisGame; }

        public void setGotThisGame(boolean b) { gotThisGame = b; }

}

