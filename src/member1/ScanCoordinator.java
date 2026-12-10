import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ScanCoordinator {

    public ScanResult scan(String path, int threadCount, ScanProgressListener listener)
            throws InvalidFolderException, ScanFailedException {
        long start = System.currentTimeMillis();

        FileScanner scanner = new FileScanner();
        ArrayList<File> all = scanner.findFiles(path);

        ScanResult result = new ScanResult(path);
        result.getStats().setFolderCount(scanner.getFolderCount());

        if (threadCount < 1) {
            threadCount = 1;
        }

        // split files between threads one by one like dealing cards
        ArrayList<ArrayList<File>> parts = new ArrayList<ArrayList<File>>();
        for (int i = 0; i < threadCount; i++) {
            parts.add(new ArrayList<File>());
        }
        for (int i = 0; i < all.size(); i++) {
            parts.get(i % threadCount).add(all.get(i));
        }

        // Fixed thread pool runs all worker tasks concurrently
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            pool.submit(new ScanWorker(parts.get(i), result, listener, all.size()));
        }
        pool.shutdown();

        try {
            pool.awaitTermination(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            throw new ScanFailedException("scan got interrupted");
        }

        result.setTimeMs(System.currentTimeMillis() - start);
        result.setScanDate(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        FileLogger.log(result.getScanDate() + " | " + path + " | files=" + all.size() + " | " + result.getTimeMs() + "ms");
        return result;
    }
}
