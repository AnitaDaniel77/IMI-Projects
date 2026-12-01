package com.example.nosql;

import com.influxdb.annotations.Column;
import com.influxdb.annotations.Measurement;

import java.time.Instant;

// one reading in the sensor_data measurement
@Measurement(name = "sensor_data")
public class Db21SensorData {

    @Column(tag = true) // indexed, used for filtering
    private String sensorId;

    @Column(tag = true)
    private String location;

    @Column // the value being measured
    private Double temperature;

    @Column(timestamp = true) // when it was recorded
    private Instant time;

    public Db21SensorData() {
    }

    public Db21SensorData(String sensorId, String location, Double temperature, Instant time) {
        this.sensorId = sensorId;
        this.location = location;
        this.temperature = temperature;
        this.time = time;
    }

    @Override
    public String toString() {
        return sensorId + " at " + location + ": " + temperature + "C at " + time;
    }
}