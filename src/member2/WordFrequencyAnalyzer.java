import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class WordFrequencyAnalyzer implements Analyzer {
    private int topN;

    public WordFrequencyAnalyzer(int topN) {
        this.topN = topN;
    }

    public String getName() {
        return "Word Frequency";
    }

    public ArrayList<WordCount> getTopWords(ScanResult result) {
        HashMap<String, Integer> map = new HashMap<String, Integer>();

        for (FileInfo f : result.getFiles()) {
            if (!f.isTextFile()) {
                continue;
            }
            try (BufferedReader br = new BufferedReader(new FileReader(f.getPath()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.toLowerCase().split("[^a-z0-9]+");
                    for (String w : parts) {
                        if (w.length() < 3 || StopWordFilter.isStopWord(w)) {
                            continue;
                        }
                        map.put(w, map.getOrDefault(w, 0) + 1);
                    }
                }
            } catch (IOException e) {
                // file missing or locked, skip
            }
        }

        // Stream API: convert map entries to WordCount, sort descending, take top N
        List<WordCount> sorted = map.entrySet().stream()
                .map(e -> new WordCount(e.getKey(), e.getValue()))
                .sorted()
                .collect(Collectors.toList());

        return TopList.limitList(sorted, topN);
    }

    public String analyze(ScanResult result) {
        TopList<WordCount> top = new TopList<WordCount>("top " + topN + " words", getTopWords(result));
        String s = top.getTitle() + "\n";
        int rank = 1;
        for (WordCount w : top.getItems()) {
            s += rank + ". " + w.getWord() + " - " + w.getCount() + "\n";
            rank++;
        }
        return s;
    }
}
