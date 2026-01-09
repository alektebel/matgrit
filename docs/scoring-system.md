
### 2. docs/scoring-system.md

```markdown
# Scoring System – Edge Mental Math Trainer

## Philosophy

Score should roughly represent the number of elementary integer operations (add/subtract single digits mostly) needed if a person solves the problem using the most common mental math decomposition strategies.

Goal = make different operation types somewhat comparable in perceived effort.

## Basic scores

| Operation       | Example          | Score | Heuristic / Decomposition logic                              |
|-----------------|------------------|-------|----------------------------------------------------------------|
| +               | 6 + 3            | 1     | single digit + single digit                                    |
| +               | 8 + 5            | 2     | single digit + carry                                           |
| +               | 17 + 8           | 3     | teen + single with carry                                       |
| +               | 23 + 19          | 4     | two-digit + two-digit with carry                               |
| +               | 47 + 38          | 5     | two carries possible                                           |
| −               | same as +        | same  | treat subtraction symmetric to addition                        |
| ×               | 4 × 5            | 4     | ≈ smaller factor (most people add repeatedly)                  |
| ×               | 7 × 8            | 7     | smaller factor                                                 |
| ×               | 12 × 7           | 7     | smaller factor (12×7 = 7×10 + 7×2)                             |
| ×               | 13 × 14          | 13    | smaller factor                                                 |
| ÷               | 24 ÷ 6           | 4     | roughly same as multiplication inverse                         |
| ÷               | 72 ÷ 9           | ~8    | try to keep similar magnitude to ×                             |

## Matrix multiplication (benchmark mode)

For an **n×m × m×p** matrix multiplication:

- each output element requires **m multiplications + (m-1) additions**
- total score ≈ n × p × (m × mult_score + (m-1) × add_score)

Example presets:

| Size   | mults | adds  | approx score (assuming mult=4, add=1) | comment                     |
|--------|-------|-------|----------------------------------------|-----------------------------|
| 2×2    | 8     | 4     | ~36                                    | very common benchmark       |
| 2×3    | 12    | 8     | ~56                                    | slightly harder             |
| 3×3    | 27    | 18    | ~126                                   | significant effort          |

→ We start mostly with 2×2, later unlock 2×3 / 3×3 depending on progress.

## INTOS calculation


INTOS = (total_correct_score / duration_seconds) × accuracy_factor
accuracy_factor = correct_questions / total_questions   ∈ [0.0, 1.0]
text- If user finishes early → still use full requested duration
- If user makes mistakes → accuracy < 1 → INTOS lower
- After each test → new_INTOS = 0.7 × old_INTOS + 0.3 × current_test_INTOS (EMA)

## Storage

- Save each completed test:
  - timestamp
  - duration_seconds
  - total_score (raw points)
  - correct_count
  - question_count
  - computed_intos
  - mode (normal / matrix)

Used for:
- current skill estimate (last 5–10 tests EMA)
- progress graphs (daily/weekly/monthly max or average INTOS)
