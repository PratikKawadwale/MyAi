package com.example.myvoiceassistance;

import static androidx.fragment.app.FragmentManager.TAG;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView statusText;
    TextToSpeech tts;

    SpeechRecognizer speechRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, 101);
        }
//        tts=new TextToSpeech(this,status -> {
//            if(status == TextToSpeech.SUCCESS){
//                tts.setLanguage(Locale.ENGLISH);
//                tts.speak("Hello  pk",TextToSpeech.QUEUE_FLUSH,null,null);
//            }
//        });
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {

                Locale hindi = new Locale("hi", "IN");
                int result = tts.setLanguage(hindi);

                if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED) {

                    statusText.setText("Hindi not supported");
                } else {
                    speak("Hello Bhai kaise ho");
                }
            }
        });

    }
    public void speak(String text) {
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                statusText.setText("Mic permission allowed");

            } else {
                statusText.setText("Mic permission DENIED");
            }
        }
    }


    //  Button click
    public void micClicked(View view) {
        statusText.setText("Preparing...");
        startListening();
    }

    //  Common function
    private void showTryAgain() {
        statusText.setText("Try again");
    }

    // Voice Start
    private void startListening() {

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

        speechRecognizer.setRecognitionListener(new RecognitionListener() {

            @Override
            public void onReadyForSpeech(Bundle params) {
                statusText.setText("Start speaking...");
            }

            @Override
            public void onBeginningOfSpeech() {
                statusText.setText("Listening...");
            }

            @Override
            public void onRmsChanged(float rmsdB) { }

            @Override
            public void onBufferReceived(byte[] buffer) { }

            @Override
            public void onEndOfSpeech() { }

            @Override
            public void onError(int error) {
                showTryAgain();
            }

            @Override
            public void onResults(Bundle results) {

                ArrayList<String> data = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                System.out.println(data);

                if (data == null || data.size() == 0) return;

                String command = data.get(0).toLowerCase();

                statusText.setText("You said: " + command);

                if (command.contains("youtube")) {
                    openYouTube();
                    speak("YouTube Opened");
                }
                else if (command.contains("whatsapp")) {
                    speak("whatsapp Opened");
                    openWhatsApp();

                } else if (command.contains("browser")) {
                    speak("browser opened");
                    Intent i = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com"));
                    startActivity(i);

                }
                else if (command.contains("torch on")) {
                    speak("torch oned");
                    onTorch();
                }
                else if (command.contains("torch off")){
                    speak("torch offed");
                    offTorch();
                }
                else if(command.contains("instagram") ||command.contains("insta") )
                {
                    speak("insta opened");
                    openInstagram();
                }
                else {
                    statusText.setText("Command not found");
                    Log.d(TAG, "onResults: command.toString()");
                }
            }
            @Override
            public void onPartialResults(Bundle partialResults) { }

            @Override
            public void onEvent(int eventType, Bundle params) { }

        });

        speechRecognizer.startListening(intent);
    }
    private void openYouTube() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,Uri.parse("vnd.youtube://"));
            intent.setPackage("com.google.android.youtube");
            startActivity(intent);
        } catch (Exception e) {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com"));
            startActivity(i);
        }
    }
    private void openWhatsApp() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/0"));
            intent.setPackage("com.whatsapp");
            if (intent != null) {
                startActivity(intent);
            } else {
                statusText.setText("WhatsApp not installed");
            }
        } catch (Exception e) {
            statusText.setText("WhatsApp not installed");
        }
    }
    private void onTorch() {
    try {
        CameraManager camManager=(CameraManager)getSystemService(CAMERA_SERVICE);
        String cameraId=camManager.getCameraIdList()[0];
        camManager.setTorchMode(cameraId, true);
        statusText.setText("Torch ON");
    } catch (Exception e) {
        statusText.setText("Torch not supported");
        throw new RuntimeException(e);
    }
    }
    private void offTorch() {
        try {
            CameraManager camManager=(CameraManager)getSystemService(CAMERA_SERVICE);
            String cameraId=camManager.getCameraIdList()[0];
            camManager.setTorchMode(cameraId, false);
            statusText.setText("Torch Off");
        } catch (Exception e) {
            statusText.setText("Torch not supported");
            throw new RuntimeException(e);
        }
    }
    private void openInstagram() {
     try {
   Intent intent= new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.instagram.com"));
   intent.setPackage("com.instagram.android");
         if (intent != null) {
             startActivity(intent);
         } else {
             statusText.setText("instagram not installed");
         }
     } catch (Exception e) {
         throw new RuntimeException(e);

     }
    }

}
