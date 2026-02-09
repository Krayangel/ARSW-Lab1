/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.blacklistvalidator;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import edu.eci.arsw.spamkeywordsdatasource.BlackListSearcher;
import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;

/**
 *
 * @author Diego & Juan
 */
public class HostBlackListsValidator {

    private static final int BLACK_LIST_ALARM_COUNT = 5;
    
    /**
     * Check the given host's IP address in all the available black lists,
     * and report it as NOT Trustworthy when such IP was reported in at least
     * BLACK_LIST_ALARM_COUNT lists, or as Trustworthy in any other case.
     * The search is not exhaustive: When the number of occurrences is equal to
     * BLACK_LIST_ALARM_COUNT, the search is finished, the host reported as
     * NOT Trustworthy, and the list of the five blacklists returned.
     * @param ipaddress suspicious host's IP address.
     * @return  Blacklists numbers where the given host's IP address was found.
     */
    public List<Integer> checkHost(String ipaddress, int threads) {
        LinkedList<Integer> blackListOcurrences = new LinkedList<>();
        HostBlacklistsDataSourceFacade skds = HostBlacklistsDataSourceFacade.getInstance();
        AtomicInteger globalOccurrences = new AtomicInteger(0); 
        List<int[]> indexes = divideSegments(skds.getRegisteredServersCount(), threads);
        ArrayList<BlackListSearcher> searchers = new ArrayList<>();
        
        // Crear e iniciar todos los hilos
        for (int[] pair : indexes) {
            BlackListSearcher localThread = new BlackListSearcher(pair[0], pair[1], 
                    ipaddress, BLACK_LIST_ALARM_COUNT, globalOccurrences);
            localThread.start();
            searchers.add(localThread); 
        }
        
        // Monitorear continuamente si se alcanzó el límite
        boolean limitReached = false;
        while (!limitReached) {
            try {
                Thread.sleep(10); // Pequeña pausa para no consumir CPU
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            
            if (globalOccurrences.get() >= BLACK_LIST_ALARM_COUNT) {
                limitReached = true;
                // Detener todos los hilos
                for (BlackListSearcher searcher : searchers) {
                    searcher.stopSearch();
                }
                break;
            }
            
            // Verificar si todos los hilos terminaron por sí solos
            boolean allFinished = true;
            for (BlackListSearcher searcher : searchers) {
                if (searcher.isAlive()) {
                    allFinished = false;
                    break;
                }
            }
            if (allFinished) {
                break;
            }
        }
        
        // Esperar a que todos los hilos terminen (con timeout)
        for (BlackListSearcher s : searchers) {
            try {
                s.join(1000); // Timeout de 1 segundo
                if (s.isAlive()) {
                    s.interrupt(); // Forzar interrupción si no termina
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Recolectar resultados
        int ocurrencesCount = 0;
        int checkedListsCount = 0;
        for (BlackListSearcher s : searchers) {
            blackListOcurrences.addAll(s.getResultsIndexes());
            ocurrencesCount += s.getResultsIndexes().size();
            checkedListsCount += s.getCount();
        }
        
        // Reportar resultados
        if (ocurrencesCount >= BLACK_LIST_ALARM_COUNT) {
            skds.reportAsNotTrustworthy(ipaddress);
        } else {
            skds.reportAsTrustworthy(ipaddress);
        }
        
        LOG.log(Level.INFO, "Checked Black Lists:{0} of {1}",
                new Object[]{checkedListsCount, skds.getRegisteredServersCount()});
        
        return blackListOcurrences;
    }
    
    private static final Logger LOG = Logger.getLogger(HostBlackListsValidator.class.getName());
    
    private static List<int[]> divideSegments(int L, int N) {
        /*
        L es la longitud total 
        N es la cantidad de hilos
        */
        List<int[]> indexes = new ArrayList<>();
        int base = L / N;
        int rest = L % N;
        int start = 0;
        for (int i = 0; i < N; i++) {
            int len = base + (i < rest ? 1 : 0);
            int end = start + len;
            indexes.add(new int[]{start, end});
            start = end;
        }
        return indexes;
    }
}