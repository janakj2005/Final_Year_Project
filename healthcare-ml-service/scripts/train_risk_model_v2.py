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


# ==================================================
# PATHS
# ==================================================

PROJECT_ROOT = (
    Path(__file__)
    .resolve()
    .parent
    .parent
)

DATASET_PATH = (
    PROJECT_ROOT
    / "dataset"
    / "synthetic_patient_data_v2.csv"
)

MODEL_PATH = (
    PROJECT_ROOT
    / "models"
    / "risk_model_v2.joblib"
)


# ==================================================
# LOAD DATASET
# ==================================================

df = pd.read_csv(
    DATASET_PATH
)

print(
    "Dataset loaded:",
    df.shape
)


# ==================================================
# FEATURES
# ==================================================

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


X = df[
    feature_columns
]

y = df[
    "risk_level"
]


# ==================================================
# TRAIN / TEST SPLIT
# ==================================================

X_train, X_test, y_train, y_test = (
    train_test_split(

        X,
        y,

        test_size=0.20,

        random_state=42,

        stratify=y
    )
)


print()

print(
    "Training records:",
    len(X_train)
)

print(
    "Testing records :",
    len(X_test)
)


print()

print(
    "Training class distribution:"
)

print(
    y_train.value_counts()
)


print()

print(
    "Testing class distribution:"
)

print(
    y_test.value_counts()
)


# ==================================================
# PREPROCESSING
# ==================================================

categorical_features = [
    "gender"
]


numeric_features = [

    column

    for column
    in feature_columns

    if column
    not in categorical_features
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


# ==================================================
# RANDOM FOREST MODEL
# ==================================================

model = RandomForestClassifier(

    n_estimators=300,

    random_state=42,

    class_weight="balanced",

    n_jobs=-1
)


# ==================================================
# COMPLETE PIPELINE
# ==================================================

pipeline = Pipeline(

    steps=[

        (
            "preprocessor",
            preprocessor
        ),

        (
            "classifier",
            model
        )
    ]
)


# ==================================================
# TRAIN MODEL
# ==================================================

print()

print(
    "Training Random Forest Risk Model V2..."
)


pipeline.fit(
    X_train,
    y_train
)


print(
    "Training completed."
)


# ==================================================
# MAKE PREDICTIONS
# ==================================================

predictions = pipeline.predict(
    X_test
)


# ==================================================
# CALCULATE ACCURACY
# ==================================================

accuracy = accuracy_score(
    y_test,
    predictions
)


# ==================================================
# DISPLAY RESULTS
# ==================================================

print()

print(
    "========================================"
)

print(
    "RISK MODEL V2 RESULTS"
)

print(
    "========================================"
)


print()

print(
    f"Accuracy: {accuracy:.4f}"
)


print()

print(
    "Classification Report:"
)


report = classification_report(

    y_test,

    predictions,

    digits=4,

    zero_division=0
)


print(
    report
)


# ==================================================
# CONFUSION MATRIX
# ==================================================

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


print(
    "Confusion Matrix:"
)

print(
    matrix_df
)


# ==================================================
# SAVE MODEL
# ==================================================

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