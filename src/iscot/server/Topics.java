package iscot.server;

import iscot.enums.Areas;
import iscot.enums.TopicCategory;

public class Topics {

    private final EventQueue[][] queues = new EventQueue[TopicCategory.values().length][Areas.values().length];

    public Topics(){
        for(TopicCategory c : TopicCategory.values()){
            for (Areas a: Areas.values()){
                queues [c.ordinal()][a.ordinal()] = new EventQueue();
            }
        }
    }
    public EventQueue get(TopicCategory category, Areas area) {
        return queues[category.ordinal()][area.ordinal()];
    }
}
