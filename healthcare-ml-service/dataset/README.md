# Synthetic Patient Dataset V1

## Purpose

This dataset was synthetically generated for development and evaluation of the
AI-Driven Multi-Level Clinical Decision Support and Smart Referral Management
System prototype.

It does not contain real patient records and must not be interpreted as a
clinically validated dataset.

## Dataset Version

Version: 1.0

Random seed: 42

Number of encounters: 10,000

Number of columns: 30

## Targets

Risk prediction:
- risk_score
- risk_level

Disease classification:
- disease

## Risk Classes

- LOW
- MODERATE
- HIGH
- CRITICAL

## Important Limitation

Relationships between symptoms, vital signs, prototype disease classes and
risk scores were generated using synthetic rules and probabilistic variation.

Therefore, model performance measured on this dataset represents performance
on synthetic data and does not establish clinical diagnostic accuracy.

Real-world clinical validation would be required before healthcare use.