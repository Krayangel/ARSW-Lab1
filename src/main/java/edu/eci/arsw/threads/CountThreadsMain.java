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
    
    public static void main(String a[]){
        // Creacion de los tres hilos con los rangos solicitados
        CountThread t1 = new CountThread(0,99);
        CountThread t2 = new CountThread(99,199);
        CountThread t3 = new CountThread(200,299);
        // Inicio de los hilos con strat()
        System.out.println("Ejecucion con start");
        t1.start();
        t2.start();
        t3.start();
        // Inicio de los hilos con run()
        //System.out.println("Ejecucion con run");
        //t1.run();
        //t2.run();
        //t3.run();
    }
    
}