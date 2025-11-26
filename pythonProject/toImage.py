# -*- coding: utf-8 -*-
"""
Create by duchao on 2025/11/26
"""
import tensorflow as tf
import os
from PIL import Image

# 加载 MNIST 数据集
(x_train, y_train), (x_test, y_test) = tf.keras.datasets.mnist.load_data()

# 定义保存路径
save_dir = 'mnist_images'
if not os.path.exists(save_dir):
    os.makedirs(save_dir)

# 保存训练集图像
for i in range(len(x_train)):
    img = x_train[i]
    label = y_train[i]
    img_path = os.path.join(save_dir, f'train_{i}_label_{label}.png')
    Image.fromarray(img).save(img_path)
    if (i + 1) % 1000 == 0:
        print(f'Saved {i + 1} training images')

# 保存测试集图像
for i in range(len(x_test)):
    img = x_test[i]
    label = y_test[i]
    img_path = os.path.join(save_dir, f'test_{i}_label_{label}.png')
    Image.fromarray(img).save(img_path)
    if (i + 1) % 1000 == 0:
        print(f'Saved {i + 1} test images')

print("All images saved successfully.")