# Question Generation & Difficulty Targeting

## Target difficulty

Target_total_score = current_intos × requested_duration_seconds × 1.10
(aim ~10% harder than recent performance)

## Generation strategy

1. Get current estimated INTOS (EMA of last 5–10 tests)
2. Decide mix of operations (configurable, default: 40% +, 20% −, 20% ×, 10% ÷, 10% matrix when unlocked)
3. While total_projected_score < target_total_score:
   - pick operation type according to mix
   - pick difficulty level (number of digits, presence of carry, size of factors…)
   - generate concrete numbers
   - add projected score of that question
4. Shuffle questions
5. If including matrix: usually place 1–3 matrix questions at the end

## Progression rules (simplified)

- Very beginner (< 3 INTOS) → mostly 1-digit +, −
- ~5–10 → introduce × & ÷ small numbers
- ~15+ → two-digit, carries, small matrix 2×2
- ~40+ → larger matrix, three-digit numbers, harder carries

→ Exact thresholds in code, tunable
