package edu.eci.arsw.blacklistvalidator;

import java.util.List;

public class TestMain {
    
    public static void main(String[] args) throws InterruptedException {
        HostBlackListsValidator hblv = new HostBlackListsValidator();
        
        System.out.println("=== PRUEBA 1: IP conocida (200.24.34.55) con parada temprana ===");
        long startTime = System.currentTimeMillis();
        List<Integer> results = hblv.checkHost("200.24.34.55", 8);
        long endTime = System.currentTimeMillis();
        
        System.out.println("Resultados encontrados: " + results.size());
        System.out.println("Listas negras: " + results);
        System.out.println("Tiempo total: " + (endTime - startTime) + " ms");
        System.out.println("Se debe detener después de encontrar 5 ocurrencias (de 80,000 servidores)");
        
        System.out.println("\n=== PRUEBA 2: IP dispersa (202.24.34.55) ===");
        startTime = System.currentTimeMillis();
        results = hblv.checkHost("202.24.34.55", 8);
        endTime = System.currentTimeMillis();
        
        System.out.println("Resultados encontrados: " + results.size());
        System.out.println("Listas negras: " + results);
        System.out.println("Tiempo total: " + (endTime - startTime) + " ms");
        
        System.out.println("\n=== PRUEBA 3: IP inocente (1.1.1.1) ===");
        startTime = System.currentTimeMillis();
        results = hblv.checkHost("1.1.1.1", 8);
        endTime = System.currentTimeMillis();
        
        System.out.println("Resultados encontrados: " + results.size());
        System.out.println("Listas negras: " + results);
        System.out.println("Tiempo total: " + (endTime - startTime) + " ms");
        System.out.println("Debería revisar TODOS los servidores (80,000)");
    }
}