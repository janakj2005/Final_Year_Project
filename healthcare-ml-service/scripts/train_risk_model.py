from pathlib import Path

import joblib
import pandas as pd

from sklearn.compose import ColumnTransformer
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix
)
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder


# --------------------------------------------------
# PATHS
# --------------------------------------------------

PROJECT_ROOT = Path(__file__).resolve().parent.parent

DATASET_PATH = (
    PROJECT_ROOT
    / "dataset"
    / "synthetic_patient_data.csv"
)

MODEL_PATH = (
    PROJECT_ROOT
    / "models"
    / "risk_model_v1.joblib"
)


# --------------------------------------------------
# LOAD DATA
# --------------------------------------------------

df = pd.read_csv(DATASET_PATH)

print("Dataset loaded:", df.shape)


# --------------------------------------------------
# FEATURES
# --------------------------------------------------

feature_columns = [
    "age",
    "gender",

    "temperature",
    "systolic_bp",
    "diastolic_bp",
    "heart_rate",
    "respiratory_rate",
    "oxygen_saturation",

    "diabetes",
    "hypertension",
    "asthma",
    "heart_disease",

    "fever",
    "cough",
    "headache",
    "fatigue",
    "breathlessness",
    "chest_pain",
    "vomiting",
    "diarrhea",
    "dizziness",
    "sore_throat",
    "body_pain"
]

X = df[feature_columns]

y = df["risk_level"]


# --------------------------------------------------
# TRAIN / TEST SPLIT
# --------------------------------------------------

X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.20,
    random_state=42,
    stratify=y
)

print()
print("Training records:", len(X_train))
print("Testing records :", len(X_test))


# --------------------------------------------------
# PREPROCESSING
# --------------------------------------------------

categorical_features = [
    "gender"
]

numeric_features = [
    column
    for column in feature_columns
    if column not in categorical_features
]

preprocessor = ColumnTransformer(
    transformers=[
        (
            "gender",
            OneHotEncoder(
                handle_unknown="ignore"
            ),
            categorical_features
        ),
        (
            "numeric",
            "passthrough",
            numeric_features
        )
    ]
)


# --------------------------------------------------
# RANDOM FOREST
# --------------------------------------------------

model = RandomForestClassifier(
    n_estimators=300,
    random_state=42,
    class_weight="balanced",
    n_jobs=-1
)


# --------------------------------------------------
# PIPELINE
# --------------------------------------------------

pipeline = Pipeline(
    steps=[
        ("preprocessor", preprocessor),
        ("classifier", model)
    ]
)


# --------------------------------------------------
# TRAIN
# --------------------------------------------------

print()
print("Training Random Forest...")

pipeline.fit(
    X_train,
    y_train
)

print("Training completed.")


# --------------------------------------------------
# PREDICT
# --------------------------------------------------

predictions = pipeline.predict(
    X_test
)


# --------------------------------------------------
# EVALUATION
# --------------------------------------------------

accuracy = accuracy_score(
    y_test,
    predictions
)

print()
print("--------------------------------")
print("RISK MODEL RESULTS")
print("--------------------------------")

print(
    f"Accuracy: {accuracy:.4f}"
)

print()

print("Classification Report:")

print(
    classification_report(
        y_test,
        predictions,
        digits=4
    )
)

print("Confusion Matrix:")

labels = [
    "LOW",
    "MODERATE",
    "HIGH",
    "CRITICAL"
]

matrix = confusion_matrix(
    y_test,
    predictions,
    labels=labels
)

matrix_df = pd.DataFrame(
    matrix,
    index=labels,
    columns=labels
)

print(matrix_df)


# --------------------------------------------------
# SAVE MODEL
# --------------------------------------------------

MODEL_PATH.parent.mkdir(
    parents=True,
    exist_ok=True
)

joblib.dump(
    pipeline,
    MODEL_PATH
)

print()
print(
    f"Model saved to: {MODEL_PATH}"
)