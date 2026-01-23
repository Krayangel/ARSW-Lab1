/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;


/**
 *
 * @author hcadavid
 */
public class CountThread{
    public static class FirstThread extends Thread {
        public void run(){
            int i = 0;
            while (i < 100){
                System.out.println("Primer thread: " + i++);
            }
        }
    }

    public static class SecondThread extends Thread {
        public void run(){
            int i = 99;
            while (i < 200){
                System.out.println("Segundo thread: " + i++);
            }
        }
    }

    public static class ThirdThread extends Thread {
        public void run(){
            int i = 200;
            while (i < 300){
                System.out.println("Tercer thread: " + i++);
            }
        }
    }
}
