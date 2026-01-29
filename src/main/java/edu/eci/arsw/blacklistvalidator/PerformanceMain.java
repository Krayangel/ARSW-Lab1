package edu.eci.arsw.blacklistvalidator;

import java.util.List;

public class PerformanceMain {

    public static void main(String[] args) throws InterruptedException {
        HostBlackListsValidator hblv = new HostBlackListsValidator();
        String ipToCheck = "202.24.34.55";

        int cores = Runtime.getRuntime().availableProcessors();
        int[] threadConfigs = { 1, cores, cores * 2, 50, 100 };

        System.out.println("==================================================================");
        System.out.println("Target Host: " + ipToCheck);
        System.out.println("Cores: " + cores);
        System.out.println("Tests to run: 1, " + cores + ", " + (cores * 2) + ", 50, 100 threads");
        System.out.println("==================================================================");

        for (int threads : threadConfigs) {
            System.out.println("\nRunning with " + threads + " threads...");

            System.gc();

            long startTime = System.currentTimeMillis();
            List<Integer> result = hblv.checkHost(ipToCheck, threads);
            long endTime = System.currentTimeMillis();

            long duration = endTime - startTime;
            System.out.println("Found in " + result.size() + " lists.");
            System.out.println("Time taken: " + duration + " ms");
            System.out.println("--------------------------------------------------");

            Thread.sleep(2000);
        }

        System.out.println("Performance tests completed.");
    }
}
