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
public class CountThread extends Thread{
    private int firstNumber;
    private int secondNumber;
    // constructor para el rango de numeros
    public CountThread(int firstNumber, int secondNumber){
        this.firstNumber = firstNumber;
        this.secondNumber = secondNumber;
    }
    // creamos el hilo y su cilo de vida
    @Override
    public void run(){
        for(int i=firstNumber; i<= secondNumber; i++){
            System.out.println(i);
        }
    }
}
