from pathlib import Path

import joblib
import numpy as np
import pandas as pd

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field


# ============================================================
# APPLICATION
# ============================================================

app = FastAPI(
    title="Healthcare Clinical Decision Support ML Service",
    version="1.0.0",
    description=(
        "Prototype ML service for synthetic risk classification "
        "and presentation prediction."
    )
)


# ============================================================
# PATHS
# ============================================================

PROJECT_ROOT = Path(__file__).resolve().parent

RISK_MODEL_PATH = (
    PROJECT_ROOT
    / "models"
    / "risk_model_v2.joblib"
)

DISEASE_MODEL_PATH = (
    PROJECT_ROOT
    / "models"
    / "disease_model_v1.joblib"
)


# ============================================================
# LOAD MODELS
# ============================================================

try:

    risk_model = joblib.load(
        RISK_MODEL_PATH
    )

    disease_model = joblib.load(
        DISEASE_MODEL_PATH
    )

    print(
        "Risk model loaded successfully:"
    )

    print(
        RISK_MODEL_PATH
    )

    print(
        "Disease model loaded successfully:"
    )

    print(
        DISEASE_MODEL_PATH
    )

except Exception as exc:

    print(
        "ERROR LOADING ML MODELS:"
    )

    print(exc)

    raise


# ============================================================
# INPUT SCHEMA
# ============================================================

class PatientPredictionRequest(BaseModel):

    age: int = Field(
        ge=1,
        le=120
    )

    gender: str

    temperature: float = Field(
        ge=30,
        le=45
    )

    systolic_bp: int = Field(
        ge=50,
        le=260
    )

    diastolic_bp: int = Field(
        ge=30,
        le=180
    )

    heart_rate: int = Field(
        ge=20,
        le=250
    )

    respiratory_rate: int = Field(
        ge=5,
        le=80
    )

    oxygen_saturation: float = Field(
        ge=50,
        le=100
    )

    diabetes: int = Field(
        ge=0,
        le=1
    )

    hypertension: int = Field(
        ge=0,
        le=1
    )

    asthma: int = Field(
        ge=0,
        le=1
    )

    heart_disease: int = Field(
        ge=0,
        le=1
    )

    fever: int = Field(
        ge=0,
        le=1
    )

    cough: int = Field(
        ge=0,
        le=1
    )

    headache: int = Field(
        ge=0,
        le=1
    )

    fatigue: int = Field(
        ge=0,
        le=1
    )

    breathlessness: int = Field(
        ge=0,
        le=1
    )

    chest_pain: int = Field(
        ge=0,
        le=1
    )

    vomiting: int = Field(
        ge=0,
        le=1
    )

    diarrhea: int = Field(
        ge=0,
        le=1
    )

    dizziness: int = Field(
        ge=0,
        le=1
    )

    sore_throat: int = Field(
        ge=0,
        le=1
    )

    body_pain: int = Field(
        ge=0,
        le=1
    )


# ============================================================
# HELPER — CONVERT REQUEST TO DATAFRAME
# ============================================================

def request_to_dataframe(
    request: PatientPredictionRequest
):

    patient_data = {
        "age": request.age,
        "gender": request.gender.upper(),

        "temperature": request.temperature,

        "systolic_bp": request.systolic_bp,
        "diastolic_bp": request.diastolic_bp,

        "heart_rate": request.heart_rate,
        "respiratory_rate": request.respiratory_rate,
        "oxygen_saturation": request.oxygen_saturation,

        "diabetes": request.diabetes,
        "hypertension": request.hypertension,
        "asthma": request.asthma,
        "heart_disease": request.heart_disease,

        "fever": request.fever,
        "cough": request.cough,
        "headache": request.headache,
        "fatigue": request.fatigue,

        "breathlessness": request.breathlessness,
        "chest_pain": request.chest_pain,

        "vomiting": request.vomiting,
        "diarrhea": request.diarrhea,

        "dizziness": request.dizziness,
        "sore_throat": request.sore_throat,
        "body_pain": request.body_pain
    }

    return pd.DataFrame(
        [patient_data]
    )


# ============================================================
# ROOT ENDPOINT
# ============================================================

@app.get("/")
def root():

    return {
        "service": (
            "Healthcare Clinical Decision "
            "Support ML Service"
        ),
        "status": "running",
        "version": "1.0.0"
    }


# ============================================================
# HEALTH ENDPOINT
# ============================================================

@app.get("/health")
def health():

    return {
        "status": "UP",
        "riskModel": "risk_model_v2",
        "diseaseModel": "disease_model_v1"
    }


# ============================================================
# PREDICTION ENDPOINT
# ============================================================

@app.post("/predict")
def predict(
    request: PatientPredictionRequest
):

    try:

        patient_df = request_to_dataframe(
            request
        )


        # ====================================================
        # RISK PREDICTION
        # ====================================================

        risk_prediction = (
            risk_model.predict(
                patient_df
            )[0]
        )

        risk_probabilities = (
            risk_model.predict_proba(
                patient_df
            )[0]
        )

        risk_classifier = (
            risk_model.named_steps[
                "classifier"
            ]
        )

        risk_classes = (
            risk_classifier.classes_
        )

        risk_probability_map = {

            str(class_name):
                round(
                    float(probability),
                    4
                )

            for class_name, probability
            in zip(
                risk_classes,
                risk_probabilities
            )
        }


        predicted_risk_index = (
            np.where(
                risk_classes
                == risk_prediction
            )[0][0]
        )

        risk_confidence = float(
            risk_probabilities[
                predicted_risk_index
            ]
        )


        # ====================================================
        # DISEASE / PRESENTATION PREDICTION
        # ====================================================

        disease_probabilities = (
            disease_model.predict_proba(
                patient_df
            )[0]
        )

        disease_classifier = (
            disease_model.named_steps[
                "classifier"
            ]
        )

        disease_classes = (
            disease_classifier.classes_
        )


        top_indices = np.argsort(
            disease_probabilities
        )[::-1][:3]


        top_predictions = []


        for rank, index in enumerate(
            top_indices,
            start=1
        ):

            top_predictions.append(
                {
                    "rank": rank,

                    "condition": str(
                        disease_classes[
                            index
                        ]
                    ),

                    "probability": round(
                        float(
                            disease_probabilities[
                                index
                            ]
                        ),
                        4
                    )
                }
            )


        # ====================================================
        # RESPONSE
        # ====================================================

        return {

            "risk": {

                "level": str(
                    risk_prediction
                ),

                "confidence": round(
                    risk_confidence,
                    4
                ),

                "probabilities":
                    risk_probability_map
            },

            "topPredictions":
                top_predictions,

            "modelInfo": {

                "riskModel":
                    "risk_model_v2",

                "diseaseModel":
                    "disease_model_v1",

                "dataType":
                    "synthetic-development-data"
            },

            "disclaimer": (
                "Prototype decision-support output "
                "generated from models trained on "
                "synthetic data. This output is not "
                "a medical diagnosis and requires "
                "clinical review."
            )
        }


    except Exception as exc:

        print(
            "Prediction error:",
            exc
        )

        raise HTTPException(
            status_code=500,
            detail="Prediction failed."
        )