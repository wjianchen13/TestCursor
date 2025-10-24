package com.example.testcursor;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

public class AnimationActivity extends AppCompatActivity {

    private SVGAImageView svgaImageView;
    private SVGAParser parser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_svga);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        loadSVGAAnimation();
    }

    private void initViews() {
        svgaImageView = findViewById(R.id.svgaImageView);
        parser = new SVGAParser(this);
    }

    private void loadSVGAAnimation() {
        Log.d("AnimationActivity", "开始加载SVGA动画");
        
        // 先检查文件是否存在
        try {
            java.io.InputStream inputStream = getAssets().open("animation.svga");
            Log.d("AnimationActivity", "SVGA文件存在，大小: " + inputStream.available() + " bytes");
            inputStream.close();
        } catch (Exception e) {
            Log.e("AnimationActivity", "SVGA文件不存在或无法读取: " + e.getMessage());
            Toast.makeText(this, "SVGA文件不存在，请将animation.svga放入assets目录", Toast.LENGTH_LONG).show();
            svgaImageView.setImageResource(android.R.drawable.ic_dialog_alert);
            return;
        }
        
        try {
            // 从assets目录加载SVGA文件
            parser.decodeFromAssets("animation.svga", new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(SVGAVideoEntity videoItem) {
                    Log.d("AnimationActivity", "SVGA文件解析成功，帧数: " + videoItem.getFrames());
                    // 设置动画并开始播放
                    svgaImageView.setVideoItem(videoItem);
                    svgaImageView.startAnimation();
                    // 设置循环播放
                    svgaImageView.setLoops(0); // 0表示无限循环
                    Log.d("AnimationActivity", "SVGA动画开始播放");
                }

                @Override
                public void onError() {
                    Log.e("AnimationActivity", "SVGA文件解析失败");
                    Toast.makeText(AnimationActivity.this, "SVGA文件解析失败，请检查文件格式", Toast.LENGTH_LONG).show();
                    // 如果加载失败，显示错误信息
                    svgaImageView.setImageResource(android.R.drawable.ic_dialog_alert);
                }
            }, new SVGAParser.PlayCallback() {
                @Override
                public void onPlay(@NonNull List<? extends File> list) {
                    Log.d("AnimationActivity", "SVGA动画播放回调");
                }
            });
        } catch (Exception e) {
            Log.e("AnimationActivity", "加载SVGA文件异常: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "加载SVGA文件异常: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // 如果文件不存在，显示默认图片
            svgaImageView.setImageResource(android.R.drawable.ic_media_play);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (svgaImageView != null) {
            svgaImageView.stopAnimation();
        }
    }
}
