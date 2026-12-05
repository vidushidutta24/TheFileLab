import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Generic class: T can be any type (FileInfo, WordCount, ExtensionStat, SearchHit, etc.)
public class TopList<T> {
    private String title;
    private List<T> items;

    public TopList(String title, List<T> items) {
        this.title = title;
        this.items = items;
    }

    public String getTitle() {
        return title;
    }

    public List<T> getItems() {
        return items;
    }

    public int size() {
        return items.size();
    }

    // Generic method: works on any List<E> and returns at most n elements using Stream API
    public static <E> ArrayList<E> limitList(List<E> list, int n) {
        return new ArrayList<E>(
                list.stream()
                        .limit(n)
                        .collect(Collectors.toList())
        );
    }
}

