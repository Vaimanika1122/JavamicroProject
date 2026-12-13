PLAYSPACE — MODERN MINI-GAMES FRONTEND
======================================

CONTENTS
- index.html : Responsive arcade dashboard and game screens
- style.css  : Dark gradient/glass UI, responsive layout, motion and focus states
- app.js     : Browser-side game interactions and rules

RUN LOCALLY
1. Extract this ZIP completely (do not open index.html from inside the ZIP).
2. Open the extracted folder in VS Code.
3. Open index.html using the Live Server extension, or open it directly in a browser.
4. Keep index.html, style.css and app.js together in the same folder.

GAMES
- Rock Paper Scissors: computer opponent, round count, scores and reset.
- Tower of Hanoi: 3–5 disks, legal-move checks, move count and completion state.
- Hangman: random word bank, category, hint, keyboard input, mistakes and win/loss state.

GITHUB INTEGRATION
The target repository currently contains a JAR at its root and no frontend files.
To keep that existing project file untouched, copy this folder into the repository as
a folder named `frontend`, then run:

  git switch main
  git pull --ff-only origin main
  git switch -c feature/modern-playspace-ui
  git add frontend/
  git commit -m "Add modern PlaySpace frontend for three games"
  git push -u origin feature/modern-playspace-ui

Then open GitHub and create a pull request from `feature/modern-playspace-ui`
into `main`. Review the diff with your teammates before merging.

NOTE
This is a self-contained frontend prototype; the games currently run in JavaScript
in the browser. It is not yet connected to Java backend classes or APIs. Backend
integration can be added once the team's Java interfaces are confirmed.
