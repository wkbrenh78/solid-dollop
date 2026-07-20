package org.hornedowl.shadows;


import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import static java.nio.file.FileVisitResult.CONTINUE;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;

public class Finder extends SimpleFileVisitor<Path> {

    private final PathMatcher matcher;
    private final ArrayList<File> fileArray;

    //example string: "glob:*.{jpg,png,jpeg,JPG,PNG,JPEG}"
    public Finder(ArrayList<File> pArray, String globString) {
        fileArray = pArray;
        matcher = FileSystems.getDefault().getPathMatcher(globString);
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        Path name = file.getFileName();
        if (name != null && matcher.matches(name)) {
            fileArray.add(file.toFile());
        }
        return CONTINUE;
    }

    @Override
    public FileVisitResult visitFileFailed(Path file, IOException exc) {
        System.err.println(exc);
        return CONTINUE;
    }

}
