package com.example.callrecorderapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSION_CODE = 1000;
    MediaRecorder mediaRecorder;
    String outputFilePath;
    ArrayList<String> recordingsList;
    ArrayAdapter<String> adapter;
    ListView listView;
    Button startBtn, stopBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        listView = new ListView(this);
        startBtn = new Button(this);
        stopBtn = new Button(this);

        startBtn.setText("Start Recording");
        stopBtn.setText("Stop Recording");

        recordingsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, recordingsList);
        listView.setAdapter(adapter);

        // Layout
        setContentView(listView);
        listView.addHeaderView(startBtn);
        listView.addHeaderView(stopBtn);

        // Permission check
        if (!checkPermissions()) {
            requestPermissions();
        }

        // Load existing recordings
        loadRecordings();

        // Start recording
        startBtn.setOnClickListener(view -> {
            startRecording();
        });

        stopBtn.setOnClickListener(view -> {
            stopRecording();
        });
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                }, REQUEST_PERMISSION_CODE);
    }

    private void startRecording() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = "CallRecording_" + timeStamp + ".3gp";

            File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/CallRecordings/");
            if (!folder.exists()) folder.mkdirs();

            outputFilePath = folder.getAbsolutePath() + "/" + fileName;

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC); // or VOICE_CALL (deprecated and blocked)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.setOutputFile(outputFilePath);
            mediaRecorder.prepare();
            mediaRecorder.start();

            Toast.makeText(this, "Recording started...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Recording failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;

            Toast.makeText(this, "Recording saved: " + outputFilePath, Toast.LENGTH_SHORT).show();
            recordingsList.add(new File(outputFilePath).getName());
            adapter.notifyDataSetChanged();
        }
    }

    private void loadRecordings() {
        File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/CallRecordings/");
        if (folder.exists()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File f : files) {
                    recordingsList.add(f.getName());
                }
            }
        }
    }
}
