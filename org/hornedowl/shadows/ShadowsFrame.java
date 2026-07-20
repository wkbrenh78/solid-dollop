package org.hornedowl.shadows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 *
 * @author liberty
 */
class ShadowsFrame extends JFrame implements MouseListener, KeyListener {

    private final TransformAnim myAnim;
    private final Rectangle screenRect;

    public ShadowsFrame(String dir, int speed, int winht) {

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        GraphicsConfiguration gc = gd.getDefaultConfiguration();
        screenRect = gc.getBounds();

        myAnim = new TransformAnim(dir, speed, winht);
        myAnim.setPreferredSize(new Dimension(screenRect.width, myAnim.getBih()));

        setTitle("Shadows");
        setLayout(new BorderLayout());
        add("Center", myAnim);
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }

            @Override
            public void windowDeiconified(WindowEvent e) {
                myAnim.start();
            }

            @Override
            public void windowIconified(WindowEvent e) {
                myAnim.stop();
            }
        });
        addMouseListener(this);
        addKeyListener(this);

        pack();
    }

    //display full image when image is clicked on
    @Override
    public void mouseClicked(MouseEvent e) {

        if (myAnim.getMovers().isEmpty()) {
            return;
        }

        int xpos = e.getX();
        int ypos = e.getY();
        Thimg xthimg = null;
        for (int i = 0; i < myAnim.getMovers().size(); i++) {
            //Determine who was clicked on, if any, by x position
            if (xpos >= myAnim.getMovers().get(i).getX() && xpos < (myAnim.getMovers().get(i).getX() + myAnim.getMovers().get(i).getThumbWidth())) {
                xthimg = myAnim.getMovers().get(i);
                break;
            }
        }
        if (xthimg != null) {
            PopupDialoger pd = new PopupDialoger(this, screenRect);
            //noinspection unused
            JDialog jd = pd.createFull(xthimg, xpos, ypos);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    //pause animation
    @Override
    public void mouseEntered(MouseEvent e) {
        myAnim.stop();
    }

    //restart animation
    @Override
    public void mouseExited(MouseEvent e) {
        myAnim.start();
    }

    private TransformAnim getMyAnim() {
        return myAnim;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        int modifiersEx = e.getModifiersEx();
        //ctnrl-alt-u
        if (keyCode == 85 && modifiersEx == 640) {
            JOptionPane.showMessageDialog(this, "Created by Bill Brenholtz");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    public static void main(String arg[]) {

        String dir = null;
        int height = 100;
        int speed = 30;

        switch (arg.length) {
            case 0:
                System.out.println("missing directory");
                System.exit(0);
            case 1:
                dir = arg[0];
                System.out.println("Using speed:30 height:100");
                break;
            case 2:
                dir = arg[0];
                speed = Integer.parseInt(arg[1]);
                System.out.println("Using height:100");
                break;
            case 3:
                dir = arg[0];
                speed = Integer.parseInt(arg[1]);
                height = Integer.parseInt(arg[2]);
                break;
        }

        ShadowsFrame frame = new ShadowsFrame(dir, speed, height);
        frame.getMyAnim().collectImages("glob:*.{jpg,png,gif,JPG,PNG,GIF}");
        frame.setVisible(true);
        frame.getMyAnim().start();
    }

}
