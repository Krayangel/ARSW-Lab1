package edu.eci.arsw.spamkeywordsdatasource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
/**
 *
 * @author Diego & Juan 
 */
@SuppressWarnings("FieldMayBeFinal")
public class BlackListSearcher extends Thread{
    private int start;
    private int end;
    private String ip;
    private List<Integer> resultsIndexes; 
    private int count;
    private int limit;
    private AtomicInteger globalOccurrences;
    public BlackListSearcher(int start, int end, String ip, int limit, AtomicInteger globalOccurrences) {
        this.start = start;
        this.end = end;
        this.ip = ip;
        this.count = 0;
        this.resultsIndexes = new ArrayList<>();
        this.limit = limit;
        this.globalOccurrences = globalOccurrences;
    }
    @Override
    public void run() {
        HostBlacklistsDataSourceFacade skds = HostBlacklistsDataSourceFacade.getInstance();
        for (int i = start; i < end; i++) {
            if (globalOccurrences.get() >= limit) break;
            count++;
            if (skds.isInBlackListServer(i, ip)) {
                resultsIndexes.add(i);
                globalOccurrences.incrementAndGet(); 
            }
        }
    }
    public List<Integer> getResultsIndexes() {
        return resultsIndexes;
    }
    public int getCount() {
        return count;
    }
}