/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;

/**
 *
 * @author David & Juan 
 */
public class CountThread implements Runnable{
    private final int fistNumber;
    private final int secondNumber;
    // constric--uctor para el rango de numeros 
    public CountThread(int fistNumber, int secondNumber) {
        this.fistNumber = fistNumber;
        this.secondNumber = secondNumber;
    }
    // creamos el hilo y su ciclo de vida 
    @Override
    public void run() {
        for(int i = fistNumber; i <= secondNumber; i++){
            System.out.println(i);
        }
    }
}