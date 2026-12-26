// libraries!
import java.awt.Color;
import java.util.ArrayList;
import javalib.impworld.*;
import javalib.worldimages.FontStyle;
import javalib.worldimages.Posn;
import javalib.worldimages.TextImage;

// represents a world
class CardWorld extends World {
  ArrayList<Card> deck;
  int score;
  int flipCount;
  int moves;
  int target;
  int tick;
  boolean freeze;

  CardWorld(ArrayList<Card> deck) {
    this.deck = deck;
    this.score = 26;
    this.flipCount = 0;
    this.moves = 150; //initially set at 150. If changed, make sure to change below
    this.tick = 0;
    this.freeze = false;
    this.target = 0;
  }

  // render the current WorldScene
  public WorldScene makeScene() {
    if (this.moves == 0 || this.score == 0) {
      return drawGameEnd();
    }
    else {
      return this.draw();
    }
  }

  public WorldScene drawGameEnd() {
    if (this.score == 0) {
      WorldScene gameOver = new WorldScene(1400, 700);
      gameOver.placeImageXY(new TextImage("YOU WON! (✪‿✪)", 50, FontStyle.REGULAR, Color.black),
          700, 330);
      gameOver.placeImageXY(new TextImage(
          "PRESS R TO PLAY AGAIN", 30, FontStyle.REGULAR, Color.black), 700, 400);
      return gameOver;
    }
    else {
      WorldScene gameOver = new WorldScene(1400, 700);
      gameOver.placeImageXY(new TextImage("OUT OF MOVES! ◉︵◉", 50, FontStyle.REGULAR, Color.black),
          700, 330);
      gameOver.placeImageXY(new TextImage("PRESS R TO RESTART", 30, FontStyle.REGULAR, Color.black),
          700, 400);
      return gameOver;   
    }
  }
  

  // makeScene helper - draw the given ArrayList<Card> in 4 rows of 13 cards
  // EFFECT: set values for each card's X and Y position
  public WorldScene draw() {
    WorldScene gameScene = new WorldScene(1400, 700);
    gameScene.placeImageXY(new TextImage("MATCH THE CARDS BY RANK AND"
        + " COLOR TO DECREASE THE SCORE!", 17, FontStyle.REGULAR, Color.BLACK), 310, 34);
    gameScene.placeImageXY(new TextImage("PRESS R TO RESTART THE GAME", 
        17, FontStyle.REGULAR, Color.BLACK), 161, 70);
    gameScene.placeImageXY(new TextImage("MOVES LEFT:" + Integer.toString(moves),
        18, FontStyle.REGULAR, Color.BLACK), 1280, 35);
    gameScene.placeImageXY(new TextImage("SCORE:" + Integer.toString(score),
        18, FontStyle.REGULAR, Color.BLACK), 1300, 65);
    int posnY = 160;
    int posnX = 70;
    int rowCount = 0;
    for (Card card: deck) {
      gameScene = card.draw(gameScene, posnX, posnY);
      card.cardX = posnX;
      card.cardY = posnY;
      posnX = posnX + 105;
      rowCount = rowCount + 1;
      if (rowCount == 13) {
        posnY = posnY + 140;
        posnX = 70;
        rowCount = 0;
      }
    }
    return gameScene;
  }
  

  // on mouse event
  // if a card is clicked, flip that card and increase the flip count
  public void onMousePressed(Posn pos) {
    for (int i = 0; i < this.deck.size(); i++) {
      if (this.deck.get(i).isClicked(pos, this.freeze)) {
        if (this.deck.get(i).flip()) {
          this.flipCount = this.flipCount + 1;
        }
        if (this.flipCount == 2) {
          this.moves = this.moves - 1;
          this.freeze = true;
          this.target = this.tick + 15;
          ArrayListUtils au = new ArrayListUtils();
          if (au.isAMatch(deck)) {
            this.score = this.score - 1;
          }

        }
      }
    }
  }
  

  // on tick
  // if the flip count = 2, check if the 2 flipped cards are a match and 
  // EFFECT: reset flip count, boolean flag freeze, and flip all cards in deck over
  // EFFECT: If the cards match, decrease the score by 1
  public void onTick() {
    this.tick = this.tick + 1;
    if (this.tick ==  this.target) {
      ArrayListUtils au = new ArrayListUtils();
      this.freeze = false;
      this.flipCount = 0;
      au.backflip(deck);
    }
  }


  // on key event
  // when key "r" is pressed, reset the game
  public void onKeyEvent(String key) {
    if (key.equals("r")) {
      this.flipCount = 0;
      this.score = 26;
      this.moves = 150;
      for (Card card: deck) {
        card.isFlipped = false;
        card.isMatched = false;
      }
      ArrayListUtils au = new ArrayListUtils();
      au.shuffle(this.deck);
    }
  }
}

