package io.mapjhak.goosepatrol.components;

public class MapSettings {
    public static boolean nightMode = false;
    public static String getMapFile() {
        if (nightMode) {
            return "finalmap5nv1.tmx"; //iam yet to add collisions to this map , vll do it shortly
        } 
        else {
            return "finalmap5.tmx";
        }
    }

    public static final boolean debugMode = true;
}
