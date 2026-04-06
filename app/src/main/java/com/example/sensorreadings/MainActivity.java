package com.example.sensorreadings;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;

    private Sensor accelerometer;
    private Sensor proximity;
    private Sensor light;

    private TextView accelText, proximityText, lightText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI
        accelText = findViewById(R.id.accelText);
        proximityText = findViewById(R.id.proximityText);
        lightText = findViewById(R.id.lightText);

        // Sensor manager
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        // Get sensors
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        // Handle missing sensors
        if (accelerometer == null) {
            accelText.setText("Accelerometer: Not Available");
        }

        if (proximity == null) {
            proximityText.setText("Proximity: Not Available");
        } else {
            float maxRange = proximity.getMaximumRange();
            proximityText.setText("Proximity Max Range: " + maxRange + " cm\nWaiting...");
        }

        if (light == null) {
            lightText.setText("Light Sensor: Not Available");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if (proximity != null) {
            sensorManager.registerListener(this, proximity, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if (light != null) {
            sensorManager.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        switch (event.sensor.getType()) {

            case Sensor.TYPE_ACCELEROMETER:
                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                accelText.setText(
                        "Accelerometer (m/s²):\n" +
                                "X = " + String.format("%.2f", x) + "\n" +
                                "Y = " + String.format("%.2f", y) + "\n" +
                                "Z = " + String.format("%.2f", z)
                );

                break;

            case Sensor.TYPE_PROXIMITY:
                float distance = event.values[0];
                float max = proximity.getMaximumRange();

                String state = (distance < max) ? "NEAR" : "FAR";

                proximityText.setText(
                        "Proximity (cm): " + distance + "\n" +
                                "State: " + state
                );

                Log.d("SENSOR_DEBUG", "Proximity: " + distance);

                break;

            case Sensor.TYPE_LIGHT:
                float lux = event.values[0];

                lightText.setText(
                        "Light (lux): " + String.format("%.2f", lux)
                );

                Log.d("SENSOR_DEBUG", "Light: " + lux);

                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Optional: handle accuracy changes
    }
}