import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class DuplicateFinder implements Analyzer {

    public String getName() {
        return "Duplicate Finder";
    }

    public ArrayList<DuplicateGroup> findDuplicates(ScanResult result) {
        // Step 1: Group non-empty files by size (only same-size files can be duplicates)
        HashMap<Long, ArrayList<FileInfo>> bySize = new HashMap<Long, ArrayList<FileInfo>>();
        for (FileInfo f : result.getFiles()) {
            if (f.getSize() == 0) continue;
            bySize.computeIfAbsent(f.getSize(), k -> new ArrayList<FileInfo>()).add(f);
        }

        // Step 2: Inside each size group, compare actual file bytes
        ArrayList<DuplicateGroup> groups = new ArrayList<DuplicateGroup>();
        for (Long size : bySize.keySet()) {
            ArrayList<FileInfo> sameSize = bySize.get(size);
            if (sameSize.size() < 2) continue;

            ArrayList<DuplicateGroup> local = new ArrayList<DuplicateGroup>();
            for (FileInfo f : sameSize) {
                DuplicateGroup match = findMatchingGroup(local, f);
                if (match != null) {
                    match.add(f);
                } else {
                    DuplicateGroup g = new DuplicateGroup(size);
                    g.add(f);
                    local.add(g);
                }
            }
            for (DuplicateGroup g : local) {
                if (g.getFiles().size() > 1) groups.add(g);
            }
        }
        return groups;
    }

    private DuplicateGroup findMatchingGroup(ArrayList<DuplicateGroup> local, FileInfo f) {
        for (DuplicateGroup g : local) {
            String firstPath = g.getFiles().get(0).getPath();
            if (sameContent(firstPath, f.getPath())) {
                return g;
            }
        }
        return null;
    }

    // Returns true if two files have identical bytes
    private boolean sameContent(String p1, String p2) {
        try {
            return Files.mismatch(Path.of(p1), Path.of(p2)) == -1;
        } catch (IOException e) {
            return false;
        }
    }

    public String analyze(ScanResult result) {
        ArrayList<DuplicateGroup> groups = findDuplicates(result);
        if (groups.isEmpty()) {
            return "no duplicates found\n";
        }
        String s = "";
        int n = 1;
        for (DuplicateGroup g : groups) {
            s += "group " + n + " (" + SizeFormatter.format(g.getSize()) + " each)\n";
            for (FileInfo f : g.getFiles()) {
                s += "   " + f.getPath() + "\n";
            }
            n++;
        }
        // Stream API: sum wasted space across all duplicate groups
        long wasted = groups.stream()
                .mapToLong(g -> g.getWastedSpace())
                .sum();
        s += "\nwasted space: " + SizeFormatter.format(wasted) + "\n";
        return s;
    }
}
