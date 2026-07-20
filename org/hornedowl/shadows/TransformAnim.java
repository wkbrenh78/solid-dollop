package org.hornedowl.shadows;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import static java.awt.RenderingHints.KEY_ANTIALIASING;
import static java.awt.RenderingHints.KEY_RENDERING;
import static java.awt.RenderingHints.VALUE_ANTIALIAS_ON;
import static java.awt.RenderingHints.VALUE_RENDER_SPEED;
import java.awt.image.ImageObserver;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Animate images across a canvas.
 */
final class TransformAnim extends JPanel {

    private final List<Thimg> movers;
    private final String picRootDir;
    private final long sleepAmount;

    private int firstInLine;

    private final int biw;
    private final int bih;
    private volatile boolean running = false;
    private volatile Thread animationThread;

    public TransformAnim(String dir, int sleep, int winht) {
        
        picRootDir = dir;
        sleepAmount = sleep;
        bih = winht;

        //List of images
        movers = new ArrayList<>();

        //Get maximum screen real estate
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        GraphicsConfiguration gc = gd.getDefaultConfiguration();
        Rectangle screenRect = gc.getBounds();

        biw = screenRect.width;

    }

    //traverse a directory to get image files names
    public void collectImages(String globString) {
        Thimg newThimg;
        org.hornedowl.shadows.DirectoryCrawl dc = new org.hornedowl.shadows.DirectoryCrawl(new java.io.File(picRootDir), globString);
        dc.run();
        for (java.io.File o : dc.getFileArray()) {
            newThimg = new Thimg(o.getAbsolutePath(), bih);
            movers.add(newThimg);
        }
        firstInLine = 0;
        if (!movers.isEmpty()) {
            movers.get(firstInLine).setX(getSize().width - movers.get(firstInLine).getThumbWidth());
        }
    }

    @Override
    public void paint(Graphics g) {

        super.paint(g);

        //Nothing to paint
        if (movers.isEmpty()) {
            return;
        }

        //clear the slate
        Graphics2D g2 = (Graphics2D) g;
        g2.setBackground(getBackground());
        g2.setRenderingHint(KEY_ANTIALIASING, VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(KEY_RENDERING, VALUE_RENDER_SPEED);
        g2.clearRect(0, 0, biw, bih);

        //paint those images that are within our boundary
        for (Thimg th : movers) {
            if (th.isVisible(biw)) {
                g2.setTransform(th.getAfTran());
                g2.drawImage(th.getThumbImage(), 0, 0, (img, infoflags, x, y, width, height) -> (infoflags & ImageObserver.ALLBITS) == 0);
            }
        }
        g2.dispose();
    }

    public void start() {
        if (!running()) {
            animationThread = new Thread(() -> {

                while (running()) {
                    if (!movers.isEmpty()) {
                        //move the first image in line forward
                        movers.get(firstInLine).step();
                        //is the first in line now off screen?
                        if (movers.get(firstInLine).getX() > biw) {
                            //yes, the next Thimg in the ArrayList is now the leader
                            firstInLine++;
                            //handle Arraylist wraparound
                            if (firstInLine > movers.size() - 1) {
                                firstInLine = 0;
                            }
                            //move the new leader forward
                            movers.get(firstInLine).step();
                        }
                        //set translation for firstInLine
                        movers.get(firstInLine).setTranslation(biw);
                        //set x position and translation for everyone behind leader
                        //to end of ArrayList
                        for (int i = firstInLine; i < movers.size(); i++) {
                            if (i != firstInLine) {
                                movers.get(i).setX(movers.get(i - 1).getX() - movers.get(i).getThumbWidth());
                                movers.get(i).setTranslation(biw);
                            }
                        }
                        if (firstInLine != 0) {
                            //wrapped around so now process everyone from
                            //ArrayList(0) up to the firstInLine
                            for (int i = 0; i < firstInLine; i++) {
                                if (i == 0) {
                                    //ArrayList(0) will always be behind last
                                    //member of the ArrayList
                                    movers.get(0).setX(movers.get(movers.size() - 1).getX() - movers.get(0).getThumbWidth());
                                } else {
                                    //Everyone else is behind the index in front
                                    //of them
                                    movers.get(i).setX(movers.get(i - 1).getX() - movers.get(i).getThumbWidth());
                                }
                                movers.get(i).setTranslation(biw);
                            }
                        }
                        repaint();
                    }
                    try {
                        Thread.sleep(sleepAmount);
                    } catch (InterruptedException ignored) {
                        running = false;
                    }
                }
                running = false;
            });
            animationThread.setPriority(Thread.MIN_PRIORITY);
            animationThread.setName("RunAnimation");
            animationThread.start();
            running = true;
        }
    }

    public synchronized void stop() {
        if (animationThread != null) {
            running = false;
            animationThread.interrupt();
        }
        animationThread = null;
    }

    public List<Thimg> getMovers() {
        return movers;
    }

    public String getPicRootDir() {
        return picRootDir;
    }

    public int getFirstInLine() {
        return firstInLine;
    }

    public int getBih() {
        return bih;
    }

    private boolean running() {
        return running;
    }
}
