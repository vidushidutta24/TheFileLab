import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KeywordSearcher {

    public ArrayList<SearchHit> search(ScanResult result, String keyword, int maxHits) {
        ArrayList<SearchHit> hits = new ArrayList<SearchHit>();
        String key = keyword.toLowerCase();

        // Stream API: filter only text files
        List<FileInfo> textFiles = result.getFiles().stream()
                .filter(f -> f.isTextFile())
                .collect(Collectors.toList());

        for (FileInfo f : textFiles) {
            try (BufferedReader br = new BufferedReader(new FileReader(f.getPath()))) {
                String line;
                int lineNo = 0;
                while ((line = br.readLine()) != null) {
                    lineNo++;
                    if (line.toLowerCase().contains(key)) {
                        hits.add(new SearchHit(f.getPath(), lineNo, line.trim()));
                        if (hits.size() >= maxHits) {
                            return hits;
                        }
                    }
                }
            } catch (IOException e) {
                // skip unreadable files
            }
        }
        return hits;
    }
}
