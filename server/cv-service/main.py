from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import JSONResponse

from blur import calculate_blur_score
from face_detection import detect_faces

from face_visibility import analyze_face_visibility
from rejection_reasons import RejectionReason

from rejection_reasons import RejectionReason
from rules import BLUR_THRESHOLD, MIN_FACE_AREA_RATIO

app = FastAPI()

@app.post("/validate-profile-image")
async def validate_profile_image(file: UploadFile = File(...)):
    if not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="File is not an image")

    image_bytes = await file.read()
    rejection_reasons = []

    try:
        blur_score = float(calculate_blur_score(image_bytes))
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

    if blur_score < BLUR_THRESHOLD:
        rejection_reasons.append(RejectionReason.IMAGE_BLURRY)

    try:
        face_result = detect_faces(image_bytes)
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

    faces_detected = face_result["facesDetected"]

    if faces_detected == 0:
        rejection_reasons.append(RejectionReason.NO_FACE_DETECTED)
    elif faces_detected > 1:
        rejection_reasons.append(RejectionReason.MULTIPLE_FACES_DETECTED)
    else:
        face = face_result["faces"][0]
        face_area = face["width"] * face["height"]

        if face_area < MIN_FACE_AREA_RATIO:
            rejection_reasons.append(RejectionReason.FACE_TOO_SMALL)

    visibility = analyze_face_visibility(image_bytes)

    if not visibility["faceVisible"]:
        rejection_reasons.append(RejectionReason.FACE_OCCLUDED)

    if visibility["maskDetected"]:
        rejection_reasons.append(RejectionReason.FACE_OCCLUDED)

    if visibility["sunglasses"]:
        rejection_reasons.append(RejectionReason.SUNGLASSES_DETECTED)

    if visibility["filterDetected"]:
        rejection_reasons.append(RejectionReason.FACE_FILTER_DETECTED)

    is_valid = len(rejection_reasons) == 0

    return {
        "isValid": is_valid,
        "rejectionReasons": rejection_reasons,
        "metrics": {
            "blurScore": round(blur_score, 2),
            "facesDetected": faces_detected
        }
    }
