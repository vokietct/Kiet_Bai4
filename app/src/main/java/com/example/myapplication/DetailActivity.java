package com.example.myapplication;

import android.net.Uri;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.github.chrisbanes.photoview.PhotoView;

import java.util.ArrayList;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private ArrayList<Uri> uris;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        viewPager = findViewById(R.id.viewPager);

        uris = getIntent().getParcelableArrayListExtra("uris");
        int start = getIntent().getIntExtra("start", 0);

        viewPager.setAdapter(new PhotoPagerAdapter(uris));
        viewPager.setCurrentItem(start, false);

        // Transition effect
        viewPager.setPageTransformer(new DepthTransformer());

        // Three-finger swipe to change page
        setupThreeFingerSwipe();
    }

    private void setupThreeFingerSwipe() {
        final GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null)
                    return false;
                float dx = e2.getX() - e1.getX();
                if (Math.abs(dx) > SWIPE_THRESHOLD) {
                    if (dx < 0)
                        viewPager.setCurrentItem(Math.min(viewPager.getCurrentItem() + 1, uris.size() - 1), true);
                    else
                        viewPager.setCurrentItem(Math.max(viewPager.getCurrentItem() - 1, 0), true);
                    return true;
                }
                return false;
            }
        });

        viewPager.getChildAt(0).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                // Ensure exactly 3 pointers are active to trigger swipe
                if (event.getPointerCount() == 3) {
                    detector.onTouchEvent(event);
                    return true; // consume to avoid conflict
                }
                return false;
            }
        });
    }

    // Adapter for ViewPager2 using PhotoView
    static class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.VH> {
        private final List<Uri> data;

        PhotoPagerAdapter(List<Uri> list) {
            this.data = list != null ? list : new ArrayList<>();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            PhotoView pv = new PhotoView(parent.getContext());
            pv.setAdjustViewBounds(true);
            pv.setZoomable(true);
            pv.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            return new VH(pv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Uri uri = data.get(position);
            com.bumptech.glide.Glide.with(holder.itemView.getContext()).load(uri).into(holder.photoView);
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            PhotoView photoView;

            VH(@NonNull View itemView) {
                super(itemView);
                photoView = (PhotoView) itemView;
            }
        }
    }

    // Depth PageTransformer similar to Android samples
    static class DepthTransformer implements ViewPager2.PageTransformer {
        @Override
        public void transformPage(@NonNull View page, float position) {
            int pageWidth = page.getWidth();

            if (position < -1) { // [-Infinity,-1)
                page.setAlpha(0f);
            } else if (position <= 0) { // [-1,0]
                page.setAlpha(1f);
                page.setTranslationX(0f);
                page.setScaleX(1f);
                page.setScaleY(1f);
            } else if (position <= 1) { // (0,1]
                page.setAlpha(1 - position);
                page.setTranslationX(pageWidth * -position);
                float scaleFactor = 0.75f + (1 - 0.75f) * (1 - Math.abs(position));
                page.setScaleX(scaleFactor);
                page.setScaleY(scaleFactor);
            } else {
                page.setAlpha(0f);
            }
        }
    }
}
