import cv2
import numpy as np
import mediapipe as mp

mp_face_mesh = mp.solutions.face_mesh

# Stable landmarks
LEFT_EYE = [33, 133]
RIGHT_EYE = [362, 263]
NOSE_TIP = 1
LEFT_CHEEK = 234
RIGHT_CHEEK = 454
UPPER_LIP = 13
LOWER_LIP = 14


def analyze_face_visibility(image_bytes: bytes):
    np_arr = np.frombuffer(image_bytes, np.uint8)
    image = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

    if image is None:
        raise ValueError("Invalid image")

    h, w, _ = image.shape
    image_rgb = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)

    with mp_face_mesh.FaceMesh(
        static_image_mode=True,
        max_num_faces=1,
        refine_landmarks=False,
        min_detection_confidence=0.6,
    ) as face_mesh:

        results = face_mesh.process(image_rgb)

        if not results.multi_face_landmarks:
            return {
                "faceVisible": False,
                "sunglasses": False,
                "maskDetected": False,
                "filterDetected": False
            }

        landmarks = results.multi_face_landmarks[0].landmark

        def xy(idx):
            lm = landmarks[idx]
            return int(lm.x * w), int(lm.y * h)

        def patch(center, size):
            x, y = center
            return image[max(0, y-size):y+size, max(0, x-size):x+size]

        # ---------------- FACE VISIBILITY ----------------
        required = [LEFT_EYE[0], RIGHT_EYE[0], NOSE_TIP, UPPER_LIP, LOWER_LIP]
        face_visible = all(idx < len(landmarks) for idx in required)

        # ---------------- SUNGLASSES ----------------
        eye_patches = []
        for idx in LEFT_EYE + RIGHT_EYE:
            eye_patches.append(patch(xy(idx), 10))

        sunglasses = False
        grays = [cv2.cvtColor(p, cv2.COLOR_BGR2GRAY) for p in eye_patches if p.size > 0]

        if grays:
            mean_intensity = np.mean([np.mean(g) for g in grays])
            texture = np.mean([np.var(g) for g in grays])

            # BOTH dark AND flat
            if mean_intensity < 65 and texture < 15:
                sunglasses = True

        # ---------------- MASK ----------------
        mask_detected = False
        if face_visible:
            lower_patch = patch(
                ((xy(UPPER_LIP)[0] + xy(LOWER_LIP)[0]) // 2,
                 (xy(UPPER_LIP)[1] + xy(LOWER_LIP)[1]) // 2),
                25
            )

            if lower_patch.size > 0:
                gray = cv2.cvtColor(lower_patch, cv2.COLOR_BGR2GRAY)
                texture = np.var(gray)

                hsv = cv2.cvtColor(lower_patch, cv2.COLOR_BGR2HSV)
                skin_pixels = 0
                for h_val, s_val, v_val in hsv.reshape(-1, 3):
                    if 0 < h_val < 25 and 40 < s_val < 180:
                        skin_pixels += 1

                skin_ratio = skin_pixels / max(hsv.size / 3, 1)

                # Mask = flat + non-skin
                if texture < 25 and skin_ratio < 0.35:
                    mask_detected = True

        # ---------------- FACE FILTER (DOG FILTER) ----------------
        # Dog filters ALWAYS alter nose color
        filter_detected = False
        nose_patch = patch(xy(NOSE_TIP), 12)

        if nose_patch.size > 0:
            hsv = cv2.cvtColor(nose_patch, cv2.COLOR_BGR2HSV)
            skin_pixels = 0

            for h_val, s_val, v_val in hsv.reshape(-1, 3):
                if 0 < h_val < 25 and 40 < s_val < 180:
                    skin_pixels += 1

            skin_ratio = skin_pixels / max(hsv.size / 3, 1)

            # Nose is NOT skin-colored → overlay
            if skin_ratio < 0.25:
                filter_detected = True

        return {
            "faceVisible": face_visible,
            "sunglasses": sunglasses,
            "maskDetected": mask_detected,
            "filterDetected": filter_detected
        }
