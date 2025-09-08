import cv2
import os

def resize_images(input_folder, output_folder, size=(128, 128)):
    os.makedirs(output_folder, exist_ok=True)
    for filename in os.listdir(input_folder):
        if filename.lower().endswith(('.jpg', '.png', '.jpeg')):
            path = os.path.join(input_folder, filename)
            img = cv2.imread(path)
            if img is None:
                print(f"Skip: {filename} (nu poate fi citită)")
                continue
            resized = cv2.resize(img, size)
            output_path = os.path.join(output_folder, filename)
            cv2.imwrite(output_path, resized)
            print(f"✔ Redimensionat: {filename}")

if __name__ == "__main__":
    resize_images("src\modelData\positive", "src\modelData\positive")
