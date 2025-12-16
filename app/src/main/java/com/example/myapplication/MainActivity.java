package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_STORAGE = 1001;
    private RecyclerView rv;
    private ImageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        rv = findViewById(R.id.rvImages);
        rv.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new ImageAdapter(this);
        rv.setAdapter(adapter);

        adapter.setOnItemClick(position -> {
            ArrayList<Uri> data = new ArrayList<>(adapter.getItems());
            Intent i = new Intent(MainActivity.this, DetailActivity.class);
            i.putParcelableArrayListExtra("uris", data);
            i.putExtra("start", position);
            startActivity(i);
        });

        checkAndLoad();
    }

    private void checkAndLoad() {
        String perm = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[] { perm }, REQ_STORAGE);
        } else {
            loadImages();
        }
    }

    private void loadImages() {
        List<Uri> uris = new ArrayList<>();
        String[] projection = { MediaStore.Images.Media._ID };
        String sort = MediaStore.Images.Media.DATE_ADDED + " DESC";
        try (android.database.Cursor cursor = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sort)) {
            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idCol);
                    Uri uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                    uris.add(uri);
                }
            }
        }
        adapter.setData(uris);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_STORAGE && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadImages();
        }
    }
}
