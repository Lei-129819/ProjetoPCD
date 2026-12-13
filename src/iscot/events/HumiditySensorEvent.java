package iscot.events;

import iscot.enums.Areas;
public class HumiditySensorEvent extends SensorEvent{

    public HumiditySensorEvent(Areas area, String deviceId, double reading){
        super(area,deviceId,reading);
    }

    @Override
    public String toString(){
        return "[HumiditySensorEvent] " + super.toString() + " %";
    }
}
