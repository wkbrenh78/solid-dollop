package org.hornedowl.shadows;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

public class DirectoryCrawl {

    private final ArrayList<File> fileArray = new ArrayList<>();
    private final File startDir;
    private final String globString;

    //example string: "glob:*.{jpg,png,jpeg,JPG,PNG,JPEG}"
    public DirectoryCrawl(File start, String gString) {
        startDir = start;
        globString = gString;
    }

    public void run() {
        if (startDir == null) {
            return;
        }
        if (!startDir.exists()) {
            return;
        }
        try {
            Files.walkFileTree(Paths.get(startDir.getAbsolutePath()), new Finder(fileArray, globString));
        } catch (IOException ignored) {
        }
    }

    public ArrayList<File> getFileArray() {
        return fileArray;
    }

}
