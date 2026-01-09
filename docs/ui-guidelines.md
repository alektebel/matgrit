# UI Guidelines – Edge Mental Math Trainer

## Global rules

- Theme: dark only (background #0F0F0F – #121212 range)
- Text: mostly white / light gray, large font sizes (≥20sp for numbers/questions)
- Accents: one calm color (e.g. #2196F3 blue or #4CAF50 green)
- No shadows, minimal elevation
- Padding generous (24–32 dp)
- Buttons large (min 56 dp height)

## Three tabs (BottomNavigation)

1. Test (icon: play arrow / brain)
   Main screen: big centered button "Start Edge Test"
   After start: big expression + numeric input + big "Next" button

2. Progress (icon: trending up / chart)
   - Four sections: Today – 7 days – 30 days – All time
   - Each shows simple line chart + current INTOS + best INTOS
   - Option: toggle between average / best

3. Settings (icon: settings)
   - Test duration slider (30 s – 5 min)
   - Toggle matrix benchmarks
   - Operation type weights / toggles
   - About / scoring explanation link

## During test

- Top: timer countdown
- Center: very large expression (e.g. 47 + 38 = )
- Bottom: numeric keypad or direct input field
- After answer: green/red flash + correct answer if wrong (briefly)
- After test: summary screen (INTOS, accuracy, score, streak…)
