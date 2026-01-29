/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;


/**
 *
 * @author Diego & Juan 
 */
public class CountThreadsMain {
    
    @SuppressWarnings("CallToThreadRun")
    public static void main(String a[]){
        // Creacion de los tres hilos con los rangos solicitados
        CountThread t1 = new CountThread(0, 99);
        CountThread t2 = new CountThread(99, 199);
        CountThread t3 = new CountThread(200, 299);
        Thread thread1 = new Thread(t1);
        Thread thread2 = new Thread(t2);
        Thread thread3 = new Thread(t3);
        // Inicio de los hilos con run()
        System.out.println("EJECUCION DE LOS HILOS ON RUN");
        System.out.println("*****************************");
        thread1.run();
        thread2.run();
        thread3.run();
        System.out.println("TERMINA EJECUCION DE LOS HILOS ON RUN");
        System.out.println("*************************************");
        // Inicio de los hilos con strat()
        System.out.println("EJECUCION DE LOS HILOS ON START");
        System.out.println("*****************************");
        thread1.start();
        thread2.start();
        thread3.start();
        System.out.println("TERMINA EJECUCION DE LOS HILOS ON START");
        System.out.println("***************************************");
    }
    
}