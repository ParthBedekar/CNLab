
package enc;

import model.Line;
import java.util.List;

public class ManchesterEncoder implements Encoder {

    @Override
    public void encode(String bits, List<Line> lines) {

        int startX = 10;
        int width = 100;

        int height = 100;
        int diff = 70;

        int high = height - diff;
        int low = height;

        // Axes
        lines.add(new Line(10, 10, 10, 150));
        lines.add(new Line(10, 1920, 70, 70));

        for (int i = 0; i < bits.length(); i++) {

            char curr = bits.charAt(i);

            int firstLevel;
            int secondLevel;

            if (curr == '0') {
                firstLevel = high;
                secondLevel = low;
            } else {
                firstLevel = low;
                secondLevel = high;
            }

            int midX = startX + width / 2;
            int endX = startX + width;

            lines.add(new Line(startX, midX,
                    firstLevel, firstLevel));

            lines.add(new Line(midX, midX,
                    firstLevel, secondLevel));

            lines.add(new Line(midX, endX,
                    secondLevel, secondLevel));


            if (i < bits.length() - 1) {

                char next = bits.charAt(i + 1);

                if (curr == next) {
                    lines.add(new Line(endX, endX,
                            secondLevel, firstLevel));
                }
            }

            startX += width;
        }
    }
}
