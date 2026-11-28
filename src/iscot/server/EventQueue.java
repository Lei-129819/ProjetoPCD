package iscot.server;

import iscot.events.Event;
import java.util.LinkedList;

public class EventQueue {
    private final LinkedList <Event> events= new LinkedList<>();

    public synchronized void put(Event e){
        events.add(e);
        notifyAll();
    }

    public synchronized Event take () throws InterruptedException{
        while (events.isEmpty()){
            wait();
        }
        return events.removeFirst();
    }
}
