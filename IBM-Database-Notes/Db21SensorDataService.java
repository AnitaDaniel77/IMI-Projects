package com.example.nosql;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.domain.WritePrecision;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

// writes, reads and cleans up sensor readings in InfluxDB
@Service
public class Db21SensorDataService {

    private final InfluxDBClient client;
    private final String bucket;
    private final String org;

    public Db21SensorDataService(@Value("${influx.url}") String url,
                                 @Value("${influx.token}") String token,
                                 @Value("${influx.org}") String org,
                                 @Value("${influx.bucket}") String bucket) {
        this.client = InfluxDBClientFactory.create(url, token.toCharArray(), org, bucket); // token as char[]
        this.bucket = bucket;
        this.org = org;
    }

    // Create: save one reading
    public void save(Db21SensorData data) {
        client.getWriteApiBlocking().writeMeasurement(WritePrecision.NS, data);
    }

    // Read: everything from the last hour
    public List<Db21SensorData> lastHour() {
        String flux = "from(bucket: \"" + bucket + "\")"
                + " |> range(start: -1h)"
                + " |> filter(fn: (r) => r._measurement == \"sensor_data\")"
                + " |> pivot(rowKey: [\"_time\"], columnKey: [\"_field\"], valueColumn: \"_value\")";
        return client.getQueryApi().query(flux, Db21SensorData.class);
    }

    // Delete: readings older than 30 days
    public void deleteOlderThan30Days() {
        OffsetDateTime start = OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC); // the very beginning
        OffsetDateTime stop = OffsetDateTime.now().minusDays(30);
        client.getDeleteApi().delete(start, stop, "_measurement=\"sensor_data\"", bucket, org);
    }
}