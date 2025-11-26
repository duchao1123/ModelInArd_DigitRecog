import numpy as np
import tensorflow as tf
from PIL import Image
from tensorflow.keras.models import load_model
import tensorflow.lite as tflite

# 加载原始模型
original_model = load_model('model.h5')  # 替换为你的原始模型文件路径
print("Original Model Input Shape:", original_model.input_shape)

# 加载 TFLite 模型
interpreter = tflite.Interpreter(model_path='model.tflite')  # 替换为你的 TFLite 模型文件路径
interpreter.allocate_tensors()

# 获取输入和输出张量
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print("TFLite Model Input Details:", input_details)


def preprocess_image(image_path):
    # 打开图片
    image = Image.open(image_path).convert('L')  # 转换为灰度图像

    # 调整图片大小为模型所需的尺寸 (28, 28)
    image = image.resize((28, 28))

    # 将图片转换为 NumPy 数组
    image_array = np.array(image)

    # 归一化像素值到 [0, 1] 范围内
    image_array = image_array / 255.0

    # 调整数组形状为 (1, 28, 28) 对于 TFLite 模型
    tflite_input_data = image_array.reshape(1, 28, 28).astype(np.float32)

    # 调整数组形状为 (1, 28, 28, 1) 对于原始模型
    original_input_data = image_array.reshape(1, 28, 28, 1).astype(np.float32)

    return original_input_data, tflite_input_data


def predict_with_original_model(model, input_data):
    # 进行预测
    predictions = model.predict(input_data)

    # 获取预测的最大概率对应的类别
    predicted_class = np.argmax(predictions, axis=1)[0]

    return predicted_class, predictions


def predict_with_tflite_model(interpreter, input_data):
    # 设置输入张量
    interpreter.set_tensor(input_details[0]['index'], input_data)

    # 运行模型
    interpreter.invoke()

    # 获取输出张量
    output_data = interpreter.get_tensor(output_details[0]['index'])

    # 获取预测的最大概率对应的类别
    predicted_class = np.argmax(output_data, axis=1)[0]

    return predicted_class, output_data


# 示例图片路径
image_path = './predict_imgs/test_4_label_4.png'  # 替换为你的图片路径

# 预处理图片
original_input_data, tflite_input_data = preprocess_image(image_path)

# 使用原始模型进行预测
original_predicted_class, original_predictions = predict_with_original_model(original_model, original_input_data)

# 使用 TFLite 模型进行预测
tflite_predicted_class, tflite_predictions = predict_with_tflite_model(interpreter, tflite_input_data)

# 打印结果
print("Original Model Predictions:")
print(f"Predicted class: {original_predicted_class}")
print(f"Predictions: {original_predictions}")

print("\nTFLite Model Predictions:")
print(f"Predicted class: {tflite_predicted_class}")
print(f"Predictions: {tflite_predictions}")

# 比较预测结果
if original_predicted_class == tflite_predicted_class:
    print("\nThe predictions from both models match.")
else:
    print("\nThe predictions from the models do not match.")