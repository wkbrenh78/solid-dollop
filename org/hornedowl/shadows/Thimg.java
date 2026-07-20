package org.hornedowl.shadows;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.ImageObserver;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.ImageIcon;

class Thimg {

    private transient Image thumbImage;
    private Point thumbPos;
    private int ix, iy;
    private Dimension thumbDimension;
    private transient AffineTransform afTran;
    private String filename;

    public Thimg() {
        filename = "";
        afTran = new AffineTransform();
        thumbPos = new Point(0, 0);
        thumbDimension = new Dimension(0, 0);
        ix = 1;
        iy = 0;
        thumbImage = null;
    }

    public Thimg(String newFile, int hite) {
        this();
        filename = newFile;
        setThumbImage(newFile, hite);
    }

    public final void setThumbImage(String filename, int ht) {
        Path checkFile = Paths.get(filename);
        ImageIcon tmpIcon;
        if (checkFile.getParent() == null) {
            tmpIcon = new ImageIcon(Thimg.class.getResource(filename));
        } else {
            tmpIcon = new ImageIcon(filename);
        }
        thumbImage = tmpIcon.getImage().getScaledInstance(-1, ht, Image.SCALE_DEFAULT);
        int w = thumbImage.getWidth((img, infoflags, x, y, width, height) -> {
            if ((infoflags & ImageObserver.HEIGHT) != 0) {
                if ((infoflags & ImageObserver.WIDTH) != 0) {
                    thumbDimension = new Dimension(width, height);
                    return false;
                }
            }
            return true;
        });
    }

    //update the transform position and wrapround if necessary
    public void step() {
        thumbPos.translate(ix, iy);
    }

    public void setTranslation(int width) {
        if (isVisible(width)) {
            afTran.setToIdentity();
            afTran.translate(thumbPos.x, thumbPos.y);
        }
    }

    public boolean isVisible(int width) {
        return (thumbPos.x >= -1 * thumbDimension.width) && (thumbPos.x <= width);
    }

    public int getThumbWidth() {
        return thumbDimension.width;
    }

    public int getX() {
        return thumbPos.x;
    }

    public void setX(int nx) {
        thumbPos.x = nx;
    }

    public Image getThumbImage() {
        return thumbImage;
    }

    public AffineTransform getAfTran() {
        return afTran;
    }

    public void setAfTran(AffineTransform afT) {
        afTran = afT;
    }

    public String getFilename() {
        return filename;
    }
}
