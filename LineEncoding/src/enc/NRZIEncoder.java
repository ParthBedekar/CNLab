package enc;

import model.Line;

import java.util.List;

public class NRZIEncoder implements Encoder{
    @Override
    public void encode(String bits, List<Line> lines) {
        int startX=10;
        int width=100;

        int height=100;
        int diff=70;
        char first=bits.charAt(0);

        lines.add(new Line(10,10,10,150));
        lines.add(new Line(10,1920,70,70));


        int prevHeight = height-diff;

        for (int i = 0; i < bits.length(); i++) {

            char curr = bits.charAt(i);

            if (curr == '1') {
                int newHeight = (prevHeight == height)
                        ? height - diff
                        : height;

                lines.add(new Line(startX, startX,
                        prevHeight, newHeight));

                prevHeight = newHeight;
            }

            lines.add(new Line(startX, startX + width,
                    prevHeight, prevHeight));

            startX += width;
        }
    }
}
