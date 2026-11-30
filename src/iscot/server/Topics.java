package iscot.server;

import iscot.enums.Areas;
import iscot.enums.TopicCategory;

public class Topics {

    private final Topic[][] topics = new Topic[TopicCategory.values().length][Areas.values().length];

    public Topics(){
        for(TopicCategory c : TopicCategory.values()){
            for (Areas a: Areas.values()){
                Topic t =new Topic();
                topics[c.ordinal()][a.ordinal()] = t;
                new Thread(t::runAdvancer).start();
            }
        }
    }
    public Topic get(TopicCategory category, Areas area) {
        return topics[category.ordinal()][area.ordinal()];
    }
}
