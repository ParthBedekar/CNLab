import enc.*;
import model.Line;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Encoder encoder=new ManchesterEncoder();
        List<Line> lines=new ArrayList<>();
        encoder.encode("01001110",lines);
        Painter painter=new Painter(lines);

        JFrame frame=new JFrame("Line Encoding");
        frame.setSize(800,600);
        frame.add(painter);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setVisible(true);

    }
}
