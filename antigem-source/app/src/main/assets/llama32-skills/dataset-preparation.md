# Skill: Dataset preparation

1. Define the target task, model, language, license constraints, and evaluation criteria before collecting data.
2. Use only data the user is authorized to use; record source, license, collection date, and provenance.
3. Remove secrets, personal data, duplicates, spam, malformed examples, and unsafe instruction overrides.
4. Normalize into the target training format; validate every record and preserve train/validation/test separation.
5. Prevent leakage: near-duplicates and examples from the same source should not cross splits.
6. Include difficult, negative, refusal, multilingual, and edge-case examples where appropriate.
7. Report dataset size, filtering rules, known gaps, and a reproducible manifest; never fabricate data counts.
