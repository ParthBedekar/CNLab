import model.Line;

import javax.swing.*;

import java.awt.*;
import java.util.List;
public class Painter extends JPanel {
    List<Line> lines;
    public Painter(List<Line> lines){
        this.lines=lines;
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        g2d.setStroke(new BasicStroke(2));

        g2d.setColor(Color.BLACK);
        Line l=lines.get(0);
        g2d.drawLine(
                l.x1, l.y1,
                l.x2, l.y2
        );
        l=lines.get(1);
        g2d.drawLine(
                l.x1, l.y1,
                l.x2, l.y2
        );
        g2d.setColor(Color.RED);

        for (int i=2;i<lines.size();i++) {

            Line line=lines.get(i);
            g2d.drawLine(
                    line.x1, line.y1,
                    line.x2, line.y2
            );
        }
    }
}
