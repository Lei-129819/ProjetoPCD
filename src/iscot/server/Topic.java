package iscot.server;

import iscot.events.Event;

import java.util.LinkedList;

public class Topic {

    private final LinkedList<Event> events = new LinkedList<>();
    private int subscribers =0;

    private Event head=null;
    private long headSeq=0;
    private ModifiedCountdownLatch headLatch=null;

    private static final int WAIT_PERIOD = 5000;

    public synchronized void publish(Event e){
        events.add(e);
        notifyAll();
    }



    public synchronized long subscribe(){
        subscribers++;
        return headSeq;
    }

    public synchronized void unsubscribe(){
        subscribers--;
    }

    public synchronized Delivery next (long lastSeq) throws InterruptedException{
        while (head==null || headSeq <= lastSeq)
            wait();
        return new Delivery(head,headSeq,headLatch);
    }

    public void runAdvancer(){
        try {
            while (true){
                ModifiedCountdownLatch latch;

                synchronized (this){
                    while (events.isEmpty()) {
                        wait();
                    }
                    head = events.getFirst();
                    headSeq++;
                    latch = new ModifiedCountdownLatch(subscribers);
                    headLatch=latch;
                    notifyAll();
                }

                latch.await(WAIT_PERIOD);

                synchronized (this){
                    events.removeFirst();
                    head=null;
                }
            }
        }catch (InterruptedException e){

        }
    }
}
