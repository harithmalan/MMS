import tensorflow as tf
from tensorflow.keras import layers, models
from tensorflow.keras.preprocessing.image import ImageDataGenerator
import numpy as np, json, os

# ── Config ──────────────────────────────────────────────
IMG_SIZE = (224, 224)
BATCH_SIZE = 32
EPOCHS = 20
TRAIN_DIR = "train"   # relative to Training_Data/
TEST_DIR  = "test"

# Class label structure:  genus/edible or genus/toxic
# Keras reads subdirectory names as class labels
# So class labels will be: "Agaricus/edible", "Agaricus/toxic", etc.

# ── Data Generators ─────────────────────────────────────
train_gen = ImageDataGenerator(
    rescale=1./255,
    rotation_range=20,
    horizontal_flip=True,
    zoom_range=0.2,
    validation_split=0.15
)

train_data = train_gen.flow_from_directory(
    TRAIN_DIR,
    target_size=IMG_SIZE,
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='training'
)

val_data = train_gen.flow_from_directory(
    TRAIN_DIR,
    target_size=IMG_SIZE,
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='validation'
)

# ── Model (MobileNetV2 Transfer Learning) ───────────────
base = tf.keras.applications.MobileNetV2(
    input_shape=(*IMG_SIZE, 3),
    include_top=False,
    weights='imagenet'
)
base.trainable = False  # freeze base layers first

model = models.Sequential([
    base,
    layers.GlobalAveragePooling2D(),
    layers.Dense(128, activation='relu'),
    layers.Dropout(0.3),
    layers.Dense(train_data.num_classes, activation='softmax')
])

model.compile(optimizer='adam', loss='categorical_crossentropy', metrics=['accuracy'])

# ── Train ────────────────────────────────────────────────
model.fit(train_data, validation_data=val_data, epochs=EPOCHS)

# Fine-tune last 30 layers of base
base.trainable = True
for layer in base.layers[:-30]:
    layer.trainable = False

model.compile(optimizer=tf.keras.optimizers.Adam(1e-5),
              loss='categorical_crossentropy', metrics=['accuracy'])
model.fit(train_data, validation_data=val_data, epochs=10)

# ── Save ─────────────────────────────────────────────────
model.save("mushroom_model.keras")
# Also save class index map
with open("class_indices.json", "w") as f:
    json.dump({v: k for k, v in train_data.class_indices.items()}, f)
print("✅ Model saved!")
