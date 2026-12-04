package enc;

import model.Line;

import java.util.List;

public interface Encoder {
    void encode(String bits, List<Line> lines);
}
