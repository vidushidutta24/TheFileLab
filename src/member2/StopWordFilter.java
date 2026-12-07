import java.util.Arrays;
import java.util.List;

public class StopWordFilter {

    private static final List<String> STOP = Arrays.asList(
            "the", "and", "for", "that", "with", "this", "from",
            "are", "not", "you", "was", "but", "have", "has",
            "all", "can", "will", "his", "her"
    );

    public static boolean isStopWord(String w) {
        return STOP.contains(w);
    }
}
