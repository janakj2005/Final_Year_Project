from pathlib import Path

import joblib
import numpy as np
import pandas as pd

from sklearn.compose import ColumnTransformer
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix,
    top_k_accuracy_score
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
    / "disease_model_v1.joblib"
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
# INPUT FEATURES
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
    "disease"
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
    "Training disease distribution:"
)

print(
    y_train.value_counts()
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


# ==================================================
# RANDOM FOREST
# ==================================================

classifier = RandomForestClassifier(

    n_estimators=400,

    random_state=42,

    class_weight="balanced",

    n_jobs=-1
)


# ==================================================
# PIPELINE
# ==================================================

pipeline = Pipeline(

    steps=[

        (
            "preprocessor",
            preprocessor
        ),

        (
            "classifier",
            classifier
        )
    ]
)


# ==================================================
# TRAIN
# ==================================================

print()

print(
    "Training Disease Prediction Model V1..."
)


pipeline.fit(
    X_train,
    y_train
)


print(
    "Training completed."
)


# ==================================================
# PREDICTIONS
# ==================================================

predictions = pipeline.predict(
    X_test
)

probabilities = pipeline.predict_proba(
    X_test
)


# ==================================================
# MODEL CLASSES
# ==================================================

trained_classifier = (
    pipeline.named_steps[
        "classifier"
    ]
)

classes = (
    trained_classifier.classes_
)


# ==================================================
# TOP-1 ACCURACY
# ==================================================

accuracy = accuracy_score(
    y_test,
    predictions
)


# ==================================================
# TOP-3 ACCURACY
# ==================================================

top3_accuracy = top_k_accuracy_score(

    y_test,

    probabilities,

    k=3,

    labels=classes
)


# ==================================================
# RESULTS
# ==================================================

print()

print(
    "========================================"
)

print(
    "DISEASE MODEL V1 RESULTS"
)

print(
    "========================================"
)


print()

print(
    f"Top-1 Accuracy: {accuracy:.4f}"
)

print(
    f"Top-3 Accuracy: {top3_accuracy:.4f}"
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

matrix = confusion_matrix(

    y_test,

    predictions,

    labels=classes
)


matrix_df = pd.DataFrame(

    matrix,

    index=classes,

    columns=classes
)


print()

print(
    "Confusion Matrix:"
)

print(
    matrix_df
)


# ==================================================
# SAMPLE TOP-3 PREDICTIONS
# ==================================================

print()

print(
    "========================================"
)

print(
    "SAMPLE TOP-3 PREDICTIONS"
)

print(
    "========================================"
)


sample_count = min(
    10,
    len(X_test)
)


for i in range(sample_count):

    probability_row = probabilities[i]

    top_indices = np.argsort(
        probability_row
    )[::-1][:3]

    print()

    print(
        f"Patient Example {i + 1}"
    )

    print(
        f"Actual: {y_test.iloc[i]}"
    )

    for rank, index in enumerate(
        top_indices,
        start=1
    ):

        disease_name = classes[
            index
        ]

        probability = probability_row[
            index
        ]

        print(
            f"{rank}. "
            f"{disease_name} "
            f"- {probability:.4f}"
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