import java.util.*;
import java.util.stream.Collectors;

public class LargestFilesFinder implements Analyzer {
    private int topN;

    public LargestFilesFinder(int topN) {
        this.topN = topN;
    }

    public String getName() {
        return "Largest Files";
    }

    public ArrayList<FileInfo> getLargest(ScanResult result) {
        // Stream API: sort files from biggest to smallest and take top N
        List<FileInfo> top = result.getFiles().stream()
                .sorted(new FileSizeComparator().reversed())
                .limit(topN)
                .collect(Collectors.toList());
        return new ArrayList<FileInfo>(top);
    }

    public String analyze(ScanResult result) {
        TopList<FileInfo> topList = new TopList<FileInfo>("top " + topN + " largest files", getLargest(result));
        String s = topList.getTitle() + "\n";
        int rank = 1;
        for (FileInfo f : topList.getItems()) {
            s += rank + ". " + SizeFormatter.format(f.getSize()) + "  " + f.getPath() + "\n";
            rank++;
        }
        return s;
    }
}
