import cv2
import numpy as np
import os
import random

def generate_random_texture(width, height):
    # Pornim cu un canvas colorat random
    img = np.random.randint(0, 256, (height, width, 3), dtype=np.uint8)

    # Adăugăm forme aleatorii
    for _ in range(random.randint(5, 15)):
        color = tuple(np.random.randint(0, 256, size=3).tolist())
        thickness = random.randint(1, 3)
        shape_type = random.choice(['line', 'rect', 'circle'])

        if shape_type == 'line':
            pt1 = (random.randint(0, width), random.randint(0, height))
            pt2 = (random.randint(0, width), random.randint(0, height))
            cv2.line(img, pt1, pt2, color, thickness)

        elif shape_type == 'rect':
            pt1 = (random.randint(0, width - 10), random.randint(0, height - 10))
            pt2 = (pt1[0] + random.randint(10, 50), pt1[1] + random.randint(10, 50))
            cv2.rectangle(img, pt1, pt2, color, thickness)

        elif shape_type == 'circle':
            center = (random.randint(0, width), random.randint(0, height))
            radius = random.randint(5, 30)
            cv2.circle(img, center, radius, color, thickness)

    return img

def generate_negative_images(output_folder, count=100):
    os.makedirs(output_folder, exist_ok=True)
    for i in range(count):
        img = generate_random_texture(1024, 1024)
        filename = os.path.join(output_folder, f"neg_{i:04d}.jpg")
        cv2.imwrite(filename, img)
    print(f"Generate {count} negative images in '{output_folder}'")

if __name__ == "__main__":
    generate_negative_images("modelData/negative", count=3000)
