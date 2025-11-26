package com.supergenius.modelbuild;

import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Random;

public class ModelBuildActivity extends AppCompatActivity {

    private Interpreter tflite;
    private TextView resultTextView;
    private ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            // 加载 TFLite 模型
            tflite = new Interpreter(loadModelFile());
        } catch (Exception e) {
            e.printStackTrace();
        }

        resultTextView = findViewById(R.id.result_text_view);
        imageView = findViewById(R.id.image_view);
        Button classifyButton = findViewById(R.id.classify_button);
        classifyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resultTextView.setText("处理中.....");
                // 处理图像并获取输入数据
                float[][] input = preprocessImage();

                // 运行模型推理
                float[][] output = new float[1][10];
                tflite.run(input, output);

                int maxIndex = 0;
                for (int i = 0; i < output[0].length; i++) {
                    if (output[0][i] > output[0][maxIndex]) {
                        maxIndex = i;
                    }
                }
                resultTextView.setText("Predicted Digit: " + maxIndex);
            }
        });
    }

    private MappedByteBuffer loadModelFile() throws Exception {
        AssetFileDescriptor fileDescriptor = this.getAssets().openFd("model.tflite");
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    static int[] id_arrays = {
            R.drawable.text0,
            R.drawable.text1,
            R.drawable.text2,
            R.drawable.text3,
            R.drawable.text4,
            R.drawable.text5,
            R.drawable.text6,
            R.drawable.text7,
            R.drawable.text8,
            R.drawable.text9,
    };
    private float[][] preprocessImage() {

        // 创建一个 Random 对象
        Random random = new Random();
        // 生成一个随机索引
        int randomIndex = random.nextInt(id_arrays.length);
        // 获取随机索引对应的元素
        int id = id_arrays[randomIndex];

        // 加载图像资源
        Bitmap originalBitmap = BitmapFactory.decodeResource(getResources(), id);
        // 调整图像大小为 28x28
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, 28, 28, true);
        imageView.setImageBitmap(resizedBitmap);

        // 创建一个 ByteBuffer 来存储像素数据
        int pixelCount = 28 * 28;
        ByteBuffer byteBuffer = convertBitmapToByteBuffer(resizedBitmap);

        // 将 ByteBuffer 转换为 float 数组
        float[][] input = new float[1][28 * 28];
        byteBuffer.rewind(); // 重置缓冲区位置
        for (int i = 0; i < pixelCount; i++) {
            input[0][i] = byteBuffer.getFloat();
        }

        return input;
    }
    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * 1 * 28 * 28); // 4 bytes per float
        byteBuffer.order(java.nio.ByteOrder.nativeOrder());

        int[] pixels = new int[28 * 28];
        bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());

        for (int pixelValue : pixels) {
            int red = (pixelValue >> 16) & 0xFF;
            int green = (pixelValue >> 8) & 0xFF;
            int blue = pixelValue & 0xFF;

            // Convert RGB to grayscale and normalize to [0, 1]
            float grayScaleValue = (red + green + blue) / 3.0f / 255.0f;
            byteBuffer.putFloat(grayScaleValue);
        }

        return byteBuffer;
    }

    @Override
    protected void onDestroy() {
        if (tflite != null) {
            tflite.close();
            tflite = null;
        }
        super.onDestroy();
    }
}