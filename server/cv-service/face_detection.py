import cv2
import numpy as np
import mediapipe as mp


def detect_faces(image_bytes: bytes):
    mp_face_detection = mp.solutions.face_detection

    np_arr = np.frombuffer(image_bytes, np.uint8)
    image = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

    if image is None:
        raise ValueError("Invalid image")

    height, width, _ = image.shape
    image_rgb = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)

    with mp_face_detection.FaceDetection(
        model_selection=0,
        min_detection_confidence=0.6
    ) as face_detection:

        results = face_detection.process(image_rgb)

        faces = []

        if results.detections:
            for detection in results.detections:
                bbox = detection.location_data.relative_bounding_box
                faces.append({
                    "confidence": float(detection.score[0]),
                    "x": float(bbox.xmin),
                    "y": float(bbox.ymin),
                    "width": float(bbox.width),
                    "height": float(bbox.height),
                })

        return {
            "facesDetected": len(faces),
            "faces": faces,
            "imageWidth": width,
            "imageHeight": height,
        }
