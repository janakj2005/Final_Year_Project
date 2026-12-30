from pathlib import Path

import numpy as np
import pandas as pd


# ==================================================
# CONFIGURATION
# ==================================================

SEED = 42
NUMBER_OF_RECORDS = 15_000

rng = np.random.default_rng(SEED)


# ==================================================
# HELPER FUNCTIONS
# ==================================================

def clamp(value, minimum, maximum):
    return max(minimum, min(value, maximum))


def yes_no(probability):
    return int(rng.random() < probability)


# ==================================================
# GENERATE ONE SYNTHETIC PATIENT ENCOUNTER
# ==================================================

def generate_patient(patient_id):

    # --------------------------------------------------
    # 1. BASIC PATIENT INFORMATION
    # --------------------------------------------------

    age = int(
        rng.integers(1, 91)
    )

    gender = rng.choice(
        [
            "MALE",
            "FEMALE",
            "OTHER"
        ],
        p=[
            0.49,
            0.49,
            0.02
        ]
    )


    # --------------------------------------------------
    # 2. EXISTING MEDICAL CONDITIONS
    # --------------------------------------------------

    diabetes_probability = min(
        0.04 + age * 0.002,
        0.30
    )

    hypertension_probability = min(
        0.03 + age * 0.003,
        0.40
    )

    heart_probability = min(
        0.01 + age * 0.0015,
        0.18
    )

    diabetes = yes_no(
        diabetes_probability
    )

    hypertension = yes_no(
        hypertension_probability
    )

    asthma = yes_no(0.08)

    heart_disease = yes_no(
        heart_probability
    )


    # --------------------------------------------------
    # 3. SYNTHETIC PRESENTATION CLASS
    # --------------------------------------------------

    disease = rng.choice(
        [
            "RESPIRATORY_INFECTION",
            "PNEUMONIA_LIKE_ILLNESS",
            "ASTHMA_EXACERBATION",
            "HYPERTENSION_RELATED",
            "GASTROENTERITIS_LIKE_ILLNESS",
            "DENGUE_LIKE_ILLNESS",
            "DIABETES_RELATED",
            "CARDIAC_RISK_PRESENTATION",
            "VIRAL_FEVER_LIKE_ILLNESS",
            "OTHER_LOW_RISK_PRESENTATION"
        ],
        p=[
            0.15,
            0.10,
            0.08,
            0.10,
            0.10,
            0.08,
            0.08,
            0.07,
            0.14,
            0.10
        ]
    )


    # --------------------------------------------------
    # 4. SYNTHETIC SEVERITY PROFILE
    # --------------------------------------------------
    #
    # This is used ONLY during data generation.
    #
    # It will NOT be provided to the ML model.
    # --------------------------------------------------

    if disease in [
        "PNEUMONIA_LIKE_ILLNESS",
        "CARDIAC_RISK_PRESENTATION"
    ]:

        severity = rng.choice(
            [
                "MILD",
                "MODERATE",
                "SEVERE",
                "CRITICAL"
            ],
            p=[
                0.20,
                0.35,
                0.30,
                0.15
            ]
        )

    elif disease == "ASTHMA_EXACERBATION":

        severity = rng.choice(
            [
                "MILD",
                "MODERATE",
                "SEVERE",
                "CRITICAL"
            ],
            p=[
                0.25,
                0.40,
                0.25,
                0.10
            ]
        )

    else:

        severity = rng.choice(
            [
                "MILD",
                "MODERATE",
                "SEVERE",
                "CRITICAL"
            ],
            p=[
                0.55,
                0.30,
                0.11,
                0.04
            ]
        )


    # --------------------------------------------------
    # 5. DEFAULT SYMPTOM PROBABILITIES
    # --------------------------------------------------

    symptom_probabilities = {

        "fever": 0.15,
        "cough": 0.12,
        "headache": 0.15,
        "fatigue": 0.20,

        "breathlessness": 0.05,
        "chest_pain": 0.04,

        "vomiting": 0.06,
        "diarrhea": 0.05,

        "dizziness": 0.08,
        "sore_throat": 0.08,
        "body_pain": 0.12
    }


    # --------------------------------------------------
    # 6. PRESENTATION-ASSOCIATED SYMPTOMS
    # --------------------------------------------------

    if disease == "RESPIRATORY_INFECTION":

        symptom_probabilities["cough"] = 0.80
        symptom_probabilities["fever"] = 0.55
        symptom_probabilities["sore_throat"] = 0.60


    elif disease == "PNEUMONIA_LIKE_ILLNESS":

        symptom_probabilities["fever"] = 0.80
        symptom_probabilities["cough"] = 0.85

        symptom_probabilities[
            "breathlessness"
        ] = 0.70

        symptom_probabilities[
            "fatigue"
        ] = 0.65


    elif disease == "ASTHMA_EXACERBATION":

        symptom_probabilities[
            "breathlessness"
        ] = 0.90

        symptom_probabilities[
            "cough"
        ] = 0.65

        asthma = 1


    elif disease == "HYPERTENSION_RELATED":

        symptom_probabilities[
            "headache"
        ] = 0.55

        symptom_probabilities[
            "dizziness"
        ] = 0.45

        hypertension = 1


    elif disease == "GASTROENTERITIS_LIKE_ILLNESS":

        symptom_probabilities[
            "vomiting"
        ] = 0.80

        symptom_probabilities[
            "diarrhea"
        ] = 0.85

        symptom_probabilities[
            "fatigue"
        ] = 0.50


    elif disease == "DENGUE_LIKE_ILLNESS":

        symptom_probabilities[
            "fever"
        ] = 0.90

        symptom_probabilities[
            "body_pain"
        ] = 0.80

        symptom_probabilities[
            "headache"
        ] = 0.65

        symptom_probabilities[
            "fatigue"
        ] = 0.70


    elif disease == "DIABETES_RELATED":

        diabetes = 1

        symptom_probabilities[
            "fatigue"
        ] = 0.65

        symptom_probabilities[
            "dizziness"
        ] = 0.35


    elif disease == "CARDIAC_RISK_PRESENTATION":

        symptom_probabilities[
            "chest_pain"
        ] = 0.85

        symptom_probabilities[
            "breathlessness"
        ] = 0.60

        symptom_probabilities[
            "dizziness"
        ] = 0.35

        if (
            age > 45
            and rng.random() < 0.40
        ):
            heart_disease = 1


    elif disease == "VIRAL_FEVER_LIKE_ILLNESS":

        symptom_probabilities[
            "fever"
        ] = 0.85

        symptom_probabilities[
            "headache"
        ] = 0.50

        symptom_probabilities[
            "body_pain"
        ] = 0.60

        symptom_probabilities[
            "fatigue"
        ] = 0.65


    # --------------------------------------------------
    # 7. GENERATE SYMPTOMS
    # --------------------------------------------------

    symptoms = {

        name: yes_no(probability)

        for name, probability
        in symptom_probabilities.items()
    }


    # --------------------------------------------------
    # 8. BASELINE VITAL SIGNS
    # --------------------------------------------------

    temperature = rng.normal(
        36.8,
        0.45
    )

    systolic_bp = rng.normal(
        118,
        13
    )

    diastolic_bp = rng.normal(
        78,
        9
    )

    heart_rate = rng.normal(
        78,
        11
    )

    respiratory_rate = rng.normal(
        16,
        3
    )

    oxygen_saturation = rng.normal(
        98,
        1.2
    )


    # --------------------------------------------------
    # 9. PRESENTATION-ASSOCIATED VITAL CHANGES
    # --------------------------------------------------

    if symptoms["fever"]:

        temperature += rng.uniform(
            0.8,
            2.3
        )

        heart_rate += rng.uniform(
            5,
            18
        )


    if disease == "PNEUMONIA_LIKE_ILLNESS":

        respiratory_rate += rng.uniform(
            4,
            12
        )

        oxygen_saturation -= rng.uniform(
            2,
            8
        )


    if disease == "ASTHMA_EXACERBATION":

        respiratory_rate += rng.uniform(
            5,
            14
        )

        oxygen_saturation -= rng.uniform(
            1,
            7
        )


    if disease == "HYPERTENSION_RELATED":

        systolic_bp += rng.uniform(
            25,
            65
        )

        diastolic_bp += rng.uniform(
            12,
            35
        )


    if disease == "GASTROENTERITIS_LIKE_ILLNESS":

        heart_rate += rng.uniform(
            3,
            15
        )

        systolic_bp -= rng.uniform(
            0,
            12
        )


    if disease == "CARDIAC_RISK_PRESENTATION":

        heart_rate += rng.uniform(
            -5,
            25
        )

        systolic_bp += rng.uniform(
            -15,
            25
        )


    # --------------------------------------------------
    # 10. SEVERITY-ASSOCIATED PHYSIOLOGY
    # --------------------------------------------------

    if severity == "MODERATE":

        heart_rate += rng.uniform(
            0,
            8
        )

        respiratory_rate += rng.uniform(
            0,
            3
        )

        oxygen_saturation -= rng.uniform(
            0,
            1.5
        )


    elif severity == "SEVERE":

        heart_rate += rng.uniform(
            8,
            22
        )

        respiratory_rate += rng.uniform(
            4,
            10
        )

        oxygen_saturation -= rng.uniform(
            2,
            6
        )

        if rng.random() < 0.35:

            systolic_bp -= rng.uniform(
                8,
                20
            )


    elif severity == "CRITICAL":

        heart_rate += rng.uniform(
            15,
            35
        )

        respiratory_rate += rng.uniform(
            8,
            18
        )

        oxygen_saturation -= rng.uniform(
            6,
            14
        )

        if rng.random() < 0.50:

            systolic_bp -= rng.uniform(
                15,
                35
            )

        if rng.random() < 0.45:

            symptoms[
                "breathlessness"
            ] = 1

        if rng.random() < 0.25:

            symptoms[
                "chest_pain"
            ] = 1


    # --------------------------------------------------
    # 11. RANDOM PATIENT VARIABILITY
    # --------------------------------------------------

    temperature += rng.normal(
        0,
        0.20
    )

    systolic_bp += rng.normal(
        0,
        5
    )

    diastolic_bp += rng.normal(
        0,
        4
    )

    heart_rate += rng.normal(
        0,
        5
    )

    respiratory_rate += rng.normal(
        0,
        2
    )

    oxygen_saturation += rng.normal(
        0,
        0.7
    )


    # --------------------------------------------------
    # 12. LIMIT VALUES
    # --------------------------------------------------

    temperature = clamp(
        temperature,
        34.0,
        42.0
    )

    systolic_bp = clamp(
        systolic_bp,
        70,
        230
    )

    diastolic_bp = clamp(
        diastolic_bp,
        40,
        140
    )

    heart_rate = clamp(
        heart_rate,
        40,
        190
    )

    respiratory_rate = clamp(
        respiratory_rate,
        8,
        50
    )

    oxygen_saturation = clamp(
        oxygen_saturation,
        75,
        100
    )


    # --------------------------------------------------
    # 13. HEIGHT / WEIGHT / BMI
    # --------------------------------------------------

    if age < 18:

        height = rng.normal(
            110 + age * 3,
            12
        )

        height = clamp(
            height,
            70,
            180
        )

        weight = rng.normal(
            10 + age * 2.5,
            8
        )

    else:

        height = rng.normal(
            165,
            10
        )

        weight = rng.normal(
            68,
            15
        )


    height = clamp(
        height,
        70,
        205
    )

    weight = clamp(
        weight,
        8,
        180
    )

    bmi = weight / (
        (height / 100) ** 2
    )


    # --------------------------------------------------
    # 14. PROTOTYPE RISK SCORE
    # --------------------------------------------------

    risk_score = 8.0


    # AGE

    if age >= 65:

        risk_score += rng.uniform(
            7,
            14
        )

    elif age <= 5:

        risk_score += rng.uniform(
            3,
            8
        )


    # OXYGEN SATURATION

    if oxygen_saturation < 90:

        risk_score += rng.uniform(
            30,
            42
        )

    elif oxygen_saturation < 94:

        risk_score += rng.uniform(
            18,
            30
        )

    elif oxygen_saturation < 96:

        risk_score += rng.uniform(
            6,
            15
        )


    # RESPIRATORY RATE

    if respiratory_rate > 30:

        risk_score += rng.uniform(
            14,
            24
        )

    elif respiratory_rate > 22:

        risk_score += rng.uniform(
            5,
            13
        )


    # TEMPERATURE

    if temperature >= 39.5:

        risk_score += rng.uniform(
            8,
            16
        )

    elif temperature >= 38:

        risk_score += rng.uniform(
            3,
            9
        )


    # HEART RATE

    if heart_rate > 130:

        risk_score += rng.uniform(
            10,
            18
        )

    elif heart_rate > 105:

        risk_score += rng.uniform(
            3,
            9
        )


    # BLOOD PRESSURE

    if systolic_bp >= 180:

        risk_score += rng.uniform(
            12,
            22
        )

    elif systolic_bp >= 160:

        risk_score += rng.uniform(
            5,
            12
        )

    if systolic_bp < 90:

        risk_score += rng.uniform(
            12,
            22
        )


    # IMPORTANT SYMPTOMS

    if symptoms["chest_pain"]:

        risk_score += rng.uniform(
            7,
            15
        )

    if symptoms["breathlessness"]:

        risk_score += rng.uniform(
            6,
            14
        )


    # COMORBIDITIES

    risk_score += (
        diabetes
        * rng.uniform(0, 5)
    )

    risk_score += (
        hypertension
        * rng.uniform(0, 4)
    )

    risk_score += (
        asthma
        * rng.uniform(0, 3)
    )

    risk_score += (
        heart_disease
        * rng.uniform(2, 8)
    )


    # --------------------------------------------------
    # 15. SYNTHETIC SEVERITY CONTRIBUTION
    # --------------------------------------------------

    if severity == "MODERATE":

        risk_score += rng.uniform(
            3,
            8
        )

    elif severity == "SEVERE":

        risk_score += rng.uniform(
            10,
            20
        )

    elif severity == "CRITICAL":

        risk_score += rng.uniform(
            20,
            35
        )


    # --------------------------------------------------
    # 16. ADD RANDOM VARIATION
    # --------------------------------------------------

    risk_score += rng.normal(
        0,
        7
    )

    risk_score = clamp(
        risk_score,
        0,
        100
    )


    # --------------------------------------------------
    # 17. RISK LEVEL
    # --------------------------------------------------

    if risk_score < 25:

        risk_level = "LOW"

    elif risk_score < 50:

        risk_level = "MODERATE"

    elif risk_score < 75:

        risk_level = "HIGH"

    else:

        risk_level = "CRITICAL"


    # --------------------------------------------------
    # 18. FINAL DATASET ROW
    # --------------------------------------------------

    return {

        "patient_id": patient_id,

        "age": age,

        "gender": gender,

        "temperature": round(
            temperature,
            1
        ),

        "systolic_bp": int(
            round(systolic_bp)
        ),

        "diastolic_bp": int(
            round(diastolic_bp)
        ),

        "heart_rate": int(
            round(heart_rate)
        ),

        "respiratory_rate": int(
            round(respiratory_rate)
        ),

        "oxygen_saturation": round(
            oxygen_saturation,
            1
        ),

        "weight": round(
            weight,
            1
        ),

        "height": round(
            height,
            1
        ),

        "bmi": round(
            bmi,
            1
        ),

        "diabetes": diabetes,

        "hypertension": hypertension,

        "asthma": asthma,

        "heart_disease": heart_disease,

        **symptoms,

        "disease": disease,

        "risk_score": round(
            risk_score,
            1
        ),

        "risk_level": risk_level
    }


# ==================================================
# GENERATE DATASET
# ==================================================

records = []

for patient_id in range(
        1,
        NUMBER_OF_RECORDS + 1):

    records.append(
        generate_patient(
            patient_id
        )
    )


df = pd.DataFrame(
    records
)


# ==================================================
# SAVE DATASET
# ==================================================

project_root = (
    Path(__file__)
    .resolve()
    .parent
    .parent
)

dataset_directory = (
    project_root
    / "dataset"
)

dataset_directory.mkdir(
    parents=True,
    exist_ok=True
)

output_file = (
    dataset_directory
    / "synthetic_patient_data_v2.csv"
)

df.to_csv(
    output_file,
    index=False
)


# ==================================================
# DISPLAY SUMMARY
# ==================================================

print()

print(
    "Dataset V2 generated successfully"
)

print(
    "---------------------------------"
)

print(
    f"Records : {len(df)}"
)

print(
    f"Columns : {len(df.columns)}"
)

print(
    f"File    : {output_file}"
)

print()

print(
    "Risk distribution:"
)

print(
    df["risk_level"]
    .value_counts()
)

print()

print(
    "Risk percentages:"
)

print(
    (
        df["risk_level"]
        .value_counts(
            normalize=True
        )
        * 100
    ).round(2)
)

print()

print(
    "Disease distribution:"
)

print(
    df["disease"]
    .value_counts()
)

print()

print(
    "Missing values:",
    int(
        df
        .isnull()
        .sum()
        .sum()
    )
)

print(
    "Duplicate rows:",
    int(
        df
        .duplicated()
        .sum()
    )
)