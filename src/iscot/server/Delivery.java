package iscot.server;

import iscot.events.Event;

public class Delivery {
    private final Event event;
    private final long seq;
    private final ModifiedCountdownLatch latch;

    public Delivery(Event event, long seq, ModifiedCountdownLatch latch){
        this.event=event;
        this.seq=seq;
        this.latch= latch;
    }

    public Event getEvent() {
        return event;
    }

    public long getSeq() {
        return seq;
    }

    public ModifiedCountdownLatch getLatch() {
        return latch;
    }
}
