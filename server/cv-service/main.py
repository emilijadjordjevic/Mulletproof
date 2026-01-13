from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import JSONResponse

from blur import calculate_blur_score
from face_detection import detect_faces

app = FastAPI()

BLUR_THRESHOLD = 100.0

@app.post("/validate-profile-image")
async def validate_profile_image(file: UploadFile = File(...)):
    if not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="File is not an image")

    image_bytes = await file.read()

    try:
        blur_score = float(calculate_blur_score(image_bytes))
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

    is_blurry = blur_score < BLUR_THRESHOLD

    try:
        face_result = detect_faces(image_bytes)
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

    faces_detected = face_result["facesDetected"]

    face_too_small = False
    if faces_detected == 1:
        face = face_result["faces"][0]
        face_area = face["width"] * face["height"]
        face_too_small = face_area < 0.10

    is_valid = (
        not is_blurry
        and faces_detected == 1
        and not face_too_small
    )

    return {
        "isValid": is_valid,
        "blur": {
            "score": round(blur_score, 2),
            "threshold": BLUR_THRESHOLD
        },
        "faces": {
            "count": faces_detected,
            "faceTooSmall": face_too_small
        }
    }
