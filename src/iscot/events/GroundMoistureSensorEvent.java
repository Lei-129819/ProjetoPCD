package iscot.events;
import iscot.enums.Areas;

public class GroundMoistureSensorEvent extends SensorEvent{

    public GroundMoistureSensorEvent(Areas area, String deviceId, double Reading){
        super(area, deviceId, Reading);
    }

    @Override
    public String toString(){
        return "[GroundMoistureSensorEvent] " + super.toString() + " %";
    }
}
