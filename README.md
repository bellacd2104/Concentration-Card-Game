# Concentration Card Game

A Concentration-style memory card game written in Java. Flip two cards at a time and try to match every pair before you run out of moves.

![starting board](images/screenshot1.png)

## How to play

- The board is a full 52-card deck, dealt face down in 4 rows of 13.
- Click a card to flip it, then click a second card.
- Two cards match if they have the **same rank and the same color**. A red 7 matches a red 7, and a black 7 matches a black 7.
- The score starts at 26 and drops by 1 for every match. Reach 0 to win.
- You get 150 moves. If they run out first, the game is over.
- Press **R** at any time to reshuffle and restart.

![mid-game](images/screenshot2.png)

![win screen](images/screenshot3.png)

![lose screen](images/screenshot4.png)

## Tech

- Java
- `javalib` (Impworld) for the game window, drawing, mouse and key events
- `tester` for unit tests

## Files

- `CardGame.java`: the `Card` class, helper classes (`ArrayListUtils`, `CardUtils`), and `ExamplesCard`, which holds the tests and launches the game
- `CardWorld.java`: the game world (scoring, moves, click handling, and drawing the board)



## Running it

The `javalib` and `tester` libraries come from the Northeastern Khoury course setup and are not included in this repo. To run the game:

1. Add the `javalib` and `tester` jars to your project's classpath.
2. Compile both `.java` files.
3. Run `ExamplesCard`. Its `testBigBang` method opens the 1400 x 700 game window.
