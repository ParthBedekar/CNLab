
package enc;

import model.Line;
import java.util.List;

public class DifferentialManchesterEncoder implements Encoder {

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
        lines.add(new Line(10, 1920, 100, 100));

        // Initial signal level
        int currentLevel = low;

        for (int i = 0; i < bits.length(); i++) {

            char curr = bits.charAt(i);

            int midX = startX + width / 2;
            int endX = startX + width;

            // Beginning transition for 0
            if (curr == '0') {

                int newLevel = (currentLevel == high) ? low : high;

                lines.add(new Line(startX, startX,
                        currentLevel, newLevel));

                currentLevel = newLevel;
            }

            // First half
            lines.add(new Line(startX, midX,
                    currentLevel, currentLevel));

            // Mandatory middle transition
            int newLevel = (currentLevel == high) ? low : high;

            lines.add(new Line(midX, midX,
                    currentLevel, newLevel));

            currentLevel = newLevel;

            // Second half
            lines.add(new Line(midX, endX,
                    currentLevel, currentLevel));

            startX += width;
        }
    }
}
