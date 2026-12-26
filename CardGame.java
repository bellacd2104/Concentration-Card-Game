// libraries!
import tester.Tester;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import javalib.impworld.WorldScene;
import javalib.worldimages.BesideImage;
import javalib.worldimages.FontStyle;
import javalib.worldimages.AboveImage;
import javalib.worldimages.OutlineMode;
import javalib.worldimages.OverlayOffsetImage;
import javalib.worldimages.Posn;
import javalib.worldimages.RectangleImage;
import javalib.worldimages.TextImage;
import javalib.worldimages.WorldImage;



// represents a card in a standard 52 card deck
class Card {
  int rank;
  String suit;
  Color color;
  boolean isFlipped;
  boolean isMatched;
  int cardX;
  int cardY;


  // constructor - takes a rank between 1 and 13, and one of the 4 standard suits
  // otherwise throws an exception
  Card(int rank, String suit) {
    this.rank = new CardUtils().assignRank(rank);
    this.suit = new CardUtils().assignSuit(suit);
    this.color = new CardUtils().assignColor(this.suit);
    this.isFlipped = false;
    this.isMatched = false;
    this.cardX = 0;
    this.cardY = 0;
  }


  // draw the front of the given card if it is flipped or the back otherwise
  public WorldScene draw(WorldScene gameScene, int posnX, int posnY) {
    if (this.isFlipped) {
      return this.drawFront(gameScene, posnX, posnY);
    }
    else {
      return this.drawBack(gameScene, posnX, posnY);
    }
  }

  // draw the back of this card and place it on the world scene
  public WorldScene drawBack(WorldScene gameScene, int posnX, int posnY) {
    WorldImage block1 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(227, 125, 161));
    WorldImage block2 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(200, 204, 255));
    WorldImage row1 = new BesideImage(block1, block2);
    WorldImage row2 = new BesideImage(block2, block1);
    WorldImage cardBack = new OverlayOffsetImage(new TextImage(
        "✿", 60, new Color(247, 170, 69)), -2, 3, new AboveImage(row1, row2));
    TextImage yay = new TextImage("yay!", 20, Color.black);
    if (!this.isMatched) {
      gameScene.placeImageXY(cardBack, posnX, posnY);
      return gameScene;
    }
    else {
      gameScene.placeImageXY(yay, posnX, posnY);
      return gameScene;
    }
  }


  // draw the front of this card and place it on the world scene
  public WorldScene drawFront(WorldScene gameScene, int posnX, int posnY) {
    gameScene.placeImageXY(
        new OverlayOffsetImage(this.rankToImage(), 25, 35, this.drawSuit()),
        posnX, posnY);
    return gameScene;
  }


  // draw this card with the suit in the middle
  public WorldImage drawSuit() {
    WorldImage blankCard = new RectangleImage(76, 110, OutlineMode.SOLID, new Color(250, 202, 221));
    return new OverlayOffsetImage(new TextImage(this.suit, 35, this.color), 8, -6, blankCard);
  }


  // convert the rank of this card to a text image
  public TextImage rankToImage() {
    int fontSize = 20;
    if (this.rank == 1) {
      return new TextImage("A", fontSize, this.color);
    }
    else if (this.rank == 11) {
      return new TextImage("J", fontSize, this.color);
    }
    else if (this.rank == 12) {
      return new TextImage("Q", fontSize, this.color);
    }
    else if (this.rank == 13) {
      return new TextImage("K", fontSize, this.color);
    }
    else {
      return new TextImage(Integer.toString(this.rank), fontSize, this.color);
    }
  }


  // are these 2 cards a match?
  // EFFECT: change boolean values for isFlipped and isMatched
  public boolean matchingCard(Card otherCard) {
    if (this.rank == otherCard.rank && this.color.equals(otherCard.color)) {
      this.isMatched = true;
      this.isFlipped = false;
      otherCard.isMatched = true;
      otherCard.isFlipped = false;
      return true;
    }
    else {
      // this.isFlipped = false;
      //otherCard.isFlipped = false;
      return false;
    }
  }


  // was this card flipped? 
  // EFFECT: if true, flip this card 
  public boolean flip() {
    if (!this.isMatched && !this.isFlipped) {
      this.isFlipped = true;
      return true;
    }
    else {
      return false;
    }
  }


  // was this card clicked on? (did the click occur within the x and y range of this card?)
  public boolean isClicked(Posn posn, boolean freeze) {
    if (!freeze) {
      return this.cardX >= posn.x - 40
          && this.cardX <= posn.x + 40
          && this.cardY >= posn.y - 60
          && this.cardY <= posn.y + 60;
    }
    else {
      return false;
    }
  }

}


// methods for ArrayList<Card>
class ArrayListUtils {

  // find the 2 flipped cards in the deck and check if they are a match
  public boolean isAMatch(ArrayList<Card> deck) {
    for (int i = 0; i < deck.size(); i++) {
      if (deck.get(i).isFlipped) {
        int firstCard = i; // found the first flipped card
        for (int j = firstCard + 1; j < deck.size(); j++) {
          if (deck.get(j).isFlipped) {
            return deck.get(firstCard).matchingCard(deck.get(j)); // compare 2 flipped cards
          }
        }
      }
    }
    return false;
  }


  // are all the cards in this ArrayList matched? (is this the end of the game?)
  public boolean allMatched(ArrayList<Card> deck) {
    for (Card card: deck) {
      if (!card.isMatched) {
        return false;
      }
    }
    return true;
  }


  // EFFECT: shuffle the deck - place the cards in the ArrayList in a random order
  public void shuffle(ArrayList<Card> deck) {
    int rand = new Random().nextInt(deck.size());
    for (int i = 0; i < deck.size(); i++) {
      this.swap(deck, rand, i);
      rand = new Random().nextInt(deck.size());
    }
  }


  // EFFECT: swap the item at the 2 given indexes in the given ArrayList<Card>
  public void swap(ArrayList<Card> deck, int index1, int index2) {
    deck.set(index2, deck.set(index1, deck.get(index2)));
  }

  // EFFECT: find all cards that are flipped and flip them back over
  public void backflip(ArrayList<Card> deck) {
    for (Card card: deck) {
      if (card.isFlipped) {
        card.isFlipped = false;
      }
    }
  }

}


// card constructor utilities
class CardUtils {

  // initializes rank if it is in the acceptable range
  // otherwise throws an exception
  public int assignRank(int rank) {
    if (rank >= 1 && rank <= 13) {
      return rank;
    }
    else {
      throw new IllegalArgumentException("rank is not in the acceptable range");
    }
  }


  // initializes suit if it is one of the 4 standard suites
  // otherwise throws an exception
  public String assignSuit(String suit) {
    if (suit.equals("♥") 
        || suit.equals("♦") 
        || suit.equals("♣") 
        || suit.equals("♠")) {
      return suit;
    }
    else {
      throw new IllegalArgumentException("suit is not one of the 4 standard suits: ♥, ♦, ♣, or ♠");
    }
  }


  // initializes color as red or black based on the input for suit
  public Color assignColor(String suit) {
    if (suit.equals("♥") || suit.equals("♦")) {
      return new Color(255, 0, 0);
    }
    else {
      return new Color(0, 0, 0);
    }
  }

}


// examples, tests, and big bang
class ExamplesCard {

  Card heartA;
  Card heart2; 
  Card heart3; 
  Card heart4; 
  Card heart5; 
  Card heart6; 
  Card heart7; 
  Card heart8; 
  Card heart9;
  Card heart10;
  Card heartJ;
  Card heartQ; 
  Card heartK; 
  Card diamondA; 
  Card diamond2;
  Card diamond3; 
  Card diamond4;
  Card diamond5;
  Card diamond6;
  Card diamond7;
  Card diamond8; 
  Card diamond9; 
  Card diamond10;
  Card diamondJ;
  Card diamondQ;
  Card diamondK;
  Card clubA;
  Card club2;
  Card club3;
  Card club4;
  Card club5;
  Card club6;
  Card club7;
  Card club8; 
  Card club9;
  Card club10; 
  Card clubJ;
  Card clubQ;
  Card clubK; 
  Card spadeA; 
  Card spade2;
  Card spade3; 
  Card spade4; 
  Card spade5;
  Card spade6;
  Card spade7; 
  Card spade8; 
  Card spade9;
  Card spade10;
  Card spadeJ;
  Card spadeQ;
  Card spadeK;

  ArrayList<Card> gameDeck;
  ArrayList<Card> heartsOnly; 
  ArrayList<Card> smallDeck;
  ArrayList<Card> twoCard;

  CardWorld testWorld;
  CardWorld testGameWorld;
  CardWorld twoCardWorld;

  void initData() {
    // Hearts
    this.heartA = new Card(1, "♥");
    this.heart2 = new Card(2, "♥");
    this.heart3 = new Card(3, "♥");
    this.heart4 = new Card(4, "♥");
    this.heart5 = new Card(5, "♥");
    this.heart6 = new Card(6, "♥");
    this.heart7 = new Card(7, "♥");
    this.heart8 = new Card(8, "♥");
    this.heart9 = new Card(9, "♥");
    this.heart10 = new Card(10, "♥");
    this.heartJ = new Card(11, "♥");
    this.heartQ = new Card(12, "♥");
    this.heartK = new Card(13, "♥");
    // Diamonds
    this.diamondA = new Card(1, "♦");
    this.diamond2 = new Card(2, "♦");
    this.diamond3 = new Card(3, "♦");
    this.diamond4 = new Card(4, "♦");
    this.diamond5 = new Card(5, "♦");
    this.diamond6 = new Card(6, "♦");
    this.diamond7 = new Card(7, "♦");
    this.diamond8 = new Card(8, "♦");
    this.diamond9 = new Card(9, "♦");
    this.diamond10 = new Card(10, "♦");
    this.diamondJ = new Card(11, "♦");
    this.diamondQ = new Card(12, "♦");
    this.diamondK = new Card(13, "♦");
    // Clubs
    this.clubA = new Card(1, "♣");
    this.club2 = new Card(2, "♣");
    this.club3 = new Card(3, "♣");
    this.club4 = new Card(4, "♣");
    this.club5 = new Card(5, "♣");
    this.club6 = new Card(6, "♣");
    this.club7 = new Card(7, "♣");
    this.club8 = new Card(8, "♣");
    this.club9 = new Card(9, "♣");
    this.club10 = new Card(10, "♣");
    this.clubJ = new Card(11, "♣");
    this.clubQ = new Card(12, "♣");
    this.clubK = new Card(13, "♣");
    // Spades
    this.spadeA = new Card(1, "♠");
    this.spade2 = new Card(2, "♠");
    this.spade3 = new Card(3, "♠");
    this.spade4 = new Card(4, "♠");
    this.spade5 = new Card(5, "♠");
    this.spade6 = new Card(6, "♠");
    this.spade7 = new Card(7, "♠");
    this.spade8 = new Card(8, "♠");
    this.spade9 = new Card(9, "♠");
    this.spade10 = new Card(10, "♠");
    this.spadeJ = new Card(11, "♠");
    this.spadeQ = new Card(12, "♠");
    this.spadeK = new Card(13, "♠");

    // game deck (for game play)
    this.gameDeck = new ArrayList<Card>(Arrays.asList(heartA, heart2, heart3, heart4, heart5,
        heart6, heart7, heart8, heart9, heart10, heartJ, heartQ, heartK, spadeA, spade2, spade3,
        spade4, spade5, spade6, spade7, spade8, spade9, spade10, spadeJ, spadeQ, spadeK, diamondA,
        diamond2, diamond3, diamond4, diamond5, diamond6, diamond7, diamond8, diamond9, diamond10,
        diamondJ, diamondQ, diamondK, clubA, club2, club3, club4, club5, club6, club7, club8,
        club9, club10, clubJ, clubQ, clubK));

    // only heart suit (for testing)
    this.heartsOnly = new ArrayList<Card>(Arrays.asList(heartA, heart2, heart3, heart4, heart5,
        heart6, heart7, heart8, heart9, heart10, heartJ, heartQ, heartK));

    // 5 cards from deck (for testing)
    this.smallDeck = new ArrayList<Card>(Arrays.asList(heart4, diamondJ, club3, clubA, spadeK));

    // 2 card deck (for testing)
    this.twoCard = new ArrayList<Card>(Arrays.asList(club8, heartK));

    // world (for testing)
    this.testWorld = new CardWorld(this.smallDeck);
    this.testGameWorld = new CardWorld(this.gameDeck);
    this.twoCardWorld = new CardWorld(this.twoCard);


  }

  // **** TESTS: CARD CLASS ****

  // tests for draw 
  void testDraw(Tester t) {
    initData();
    WorldScene expected = new WorldScene(50, 50);
    WorldImage block1 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(227, 125, 161));
    WorldImage block2 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(200, 204, 255));
    WorldImage row1 = new BesideImage(block1, block2);
    WorldImage row2 = new BesideImage(block2, block1);
    WorldImage cardBack = new OverlayOffsetImage(new TextImage(
        "✿", 60, new Color(247, 170, 69)), -2, 3, new AboveImage(row1, row2));
    expected.placeImageXY(cardBack, 10, 10);
    t.checkExpect(this.spade3.draw(new WorldScene(50, 50), 10, 10), expected);

    // flip the card over
    spade3.isFlipped = true;
    t.checkExpect(this.spade3.isFlipped, true);

    TextImage rank = new TextImage("3", 20, new Color(0, 0, 0));
    WorldImage blankCard = new RectangleImage(76, 110, OutlineMode.SOLID, new Color(250, 202, 221));
    WorldImage suit = new OverlayOffsetImage(
        new TextImage("♠", 35, new Color(0, 0, 0)), 8, -6, blankCard);
    WorldScene expected2 = new WorldScene(80, 80);
    expected2.placeImageXY(new OverlayOffsetImage(
        rank, 25, 35, suit), 20, 28);
    t.checkExpect(this.spade3.draw(new WorldScene(80, 80), 20, 28), expected2); 

    // match the card
    spade3.isFlipped = false;
    t.checkExpect(this.spade3.isFlipped, false);
    spade3.isMatched = true;
    t.checkExpect(this.spade3.isMatched, true);

    TextImage yay = new TextImage("yay!", 20, Color.black);
    WorldScene expected3 = new WorldScene(200, 500);
    expected3.placeImageXY(yay, 12, 450);
    t.checkExpect(this.spade3.draw(new WorldScene(200, 500), 12, 450), expected3);  
  }


  // tests for draw back
  void testDrawBack(Tester t) {
    initData();
    WorldScene expected = new WorldScene(630, 244);
    WorldImage block1 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(227, 125, 161));
    WorldImage block2 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(200, 204, 255));
    WorldImage row1 = new BesideImage(block1, block2);
    WorldImage row2 = new BesideImage(block2, block1);
    WorldImage cardBack = new OverlayOffsetImage(new TextImage(
        "✿", 60, new Color(247, 170, 69)), -2, 3, new AboveImage(row1, row2));
    expected.placeImageXY(cardBack, 3, 5);
    t.checkExpect(this.diamond2.drawBack(new WorldScene(630, 244), 3, 5), expected);

    // match the card
    spade2.isMatched = true;
    t.checkExpect(this.spade2.isMatched, true);
    TextImage yay = new TextImage("yay!", 20, Color.black);
    WorldScene expected2 = new WorldScene(321, 100);
    expected2.placeImageXY(yay, 40, 90);
    t.checkExpect(this.spade2.drawBack(new WorldScene(321, 100), 40, 90), expected2);  
  }


  // tests for draw front
  void testDrawFront(Tester t) {
    initData();
    heartK.isFlipped = true;
    t.checkExpect(heartK.isFlipped, true);
    TextImage rank = new TextImage("K", 20, new Color(255, 0, 0));
    WorldImage blankCard = new RectangleImage(76, 110, OutlineMode.SOLID, new Color(250, 202, 221));
    WorldImage suit = new OverlayOffsetImage(
        new TextImage("♥", 35, new Color(255, 0, 0)), 8, -6, blankCard);
    WorldScene expected = new WorldScene(300, 300);
    expected.placeImageXY(new OverlayOffsetImage(
        rank, 25, 35, suit), 88, 299);
    t.checkExpect(this.heartK.drawFront(new WorldScene(300, 300), 88, 299), expected);
  }


  // tests for draw suit 
  void testDrawSuit(Tester t) {
    initData();
    WorldImage blankCard = new RectangleImage(76, 110, OutlineMode.SOLID, new Color(250, 202, 221));
    t.checkExpect(this.heart10.drawSuit(), 
        new OverlayOffsetImage(new TextImage("♥", 35, new Color(255, 0, 0)), 8, -6, blankCard));
    t.checkExpect(this.club6.drawSuit(), 
        new OverlayOffsetImage(new TextImage("♣", 35, new Color(0, 0, 0)), 8, -6, blankCard));
    t.checkExpect(this.diamondA.drawSuit(), 
        new OverlayOffsetImage(new TextImage("♦", 35, new Color(255, 0, 0)), 8, -6, blankCard));
    t.checkExpect(this.spade2.drawSuit(), 
        new OverlayOffsetImage(new TextImage("♠", 35, new Color(0, 0, 0)), 8, -6, blankCard)); 

  }

  // tests for rank to image
  void testRankToImage(Tester t) {
    initData();
    t.checkExpect(this.heartA.rankToImage(), new TextImage("A", 20, new Color(255, 0, 0)));
    t.checkExpect(this.clubJ.rankToImage(), new TextImage("J", 20, new Color(0, 0, 0)));
    t.checkExpect(this.spadeQ.rankToImage(), new TextImage("Q", 20, new Color(0, 0, 0)));
    t.checkExpect(this.clubK.rankToImage(), new TextImage("K", 20, new Color(0, 0, 0)));
    t.checkExpect(this.diamond6.rankToImage(), new TextImage("6", 20, new Color(255, 0, 0)));
  }

  // tests for matching card
  void testMatchingCard(Tester t) {
    initData();
    t.checkExpect(this.diamond7.matchingCard(this.club10), false);
    t.checkExpect(this.heartA.matchingCard(this.spadeA), false);
    t.checkExpect(this.heartA.matchingCard(this.diamondA), true);
    t.checkExpect(this.diamond3.matchingCard(this.diamond3), true);
    t.checkExpect(this.spade4.matchingCard(this.spade5), false);
    t.checkExpect(this.spade4.matchingCard(this.heart4), false);
    t.checkExpect(this.spade4.matchingCard(this.club4), true);
  }


  // tests for flip
  void testFlip(Tester t) {
    initData();
    t.checkExpect(this.club5.isFlipped, false);
    this.club5.flip();
    t.checkExpect(this.club5.isFlipped, true);
    this.club5.flip();
    t.checkExpect(this.club5.isFlipped, true);
    initData();
    t.checkExpect(this.spade4.flip(), true);
    t.checkExpect(this.spade4.flip(), false);
    spade4.isFlipped = false;
    t.checkExpect(this.spade4.isFlipped, false);
    spade4.isMatched = true;
    t.checkExpect(this.spade4.isMatched, true);
    t.checkExpect(this.spade4.flip(), false);
  }


  // tests for is clicked
  void testIsClicked(Tester t) {
    initData();
    Posn posn = new Posn(560, 800);
    t.checkExpect(this.spade8.cardX, 0);
    t.checkExpect(this.spade8.cardY, 0);
    t.checkExpect(this.spade8.isClicked(posn, false), false);
    spade8.cardX = 523;
    spade8.cardY = 739;
    t.checkExpect(this.spade8.isClicked(posn, false), false);
    spade8.cardY = 740;
    t.checkExpect(this.spade8.isClicked(posn, false), true);
    spade8.cardX = 599;
    t.checkExpect(this.spade8.isClicked(posn, false), true);
    spade8.cardX = 600;
    t.checkExpect(this.spade8.isClicked(posn, false), true);
    spade8.cardX = 601;
    t.checkExpect(this.spade8.isClicked(posn, false), false);
    t.checkExpect(this.spade8.isClicked(posn, true), false);
  }

  // **** TESTS: CARD UTILS CLASS ****

  // test for constructor exceptions
  void testConstructor(Tester t) {
    t.checkConstructorException(new IllegalArgumentException(
        "rank is not in the acceptable range"), "Card", 14, "♦");
    t.checkConstructorException(new IllegalArgumentException(
        "rank is not in the acceptable range"), "Card", 0, "♦");
    t.checkConstructorException(new IllegalArgumentException(
        "rank is not in the acceptable range"), "Card", 50, "♦");
    t.checkConstructorException(new IllegalArgumentException(
        "suit is not one of the 4 standard suits: ♥, ♦, ♣, or ♠"), "Card", 9, "hi");
  }

  // tests for assign rank
  void testAssignRank(Tester t) {
    initData();
    CardUtils cu = new CardUtils();
    t.checkExpect(cu.assignRank(12), 12);
    t.checkExpect(cu.assignRank(1), 1); 
  }

  // tests for assign suit
  void testAssignSuit(Tester t) {
    initData();
    CardUtils cu = new CardUtils();
    t.checkExpect(cu.assignSuit("♣"), "♣");
    t.checkExpect(cu.assignSuit("♠"), "♠");
    t.checkExpect(cu.assignSuit("♦"), "♦");
    t.checkExpect(cu.assignSuit("♥"), "♥");
  }

  // tests for assign color
  void testAssignColor(Tester t) {
    initData();
    CardUtils cu = new CardUtils();
    t.checkExpect(cu.assignColor("♣"), new Color(0, 0, 0));
    t.checkExpect(cu.assignColor("♠"), new Color(0, 0, 0));
    t.checkExpect(cu.assignColor("♦"), new Color(255, 0, 0));
    t.checkExpect(cu.assignColor("♥"), new Color(255, 0, 0));
  }


  // **** TESTS: ARRAY UTILS CLASS ****

  // tests for is a match
  void testIsAMatch(Tester t) {
    initData();
    ArrayListUtils au = new ArrayListUtils();
    t.checkExpect(au.isAMatch(this.gameDeck), false);
    diamond7.isFlipped = true;
    t.checkExpect(au.isAMatch(this.gameDeck), false);
    heart7.isFlipped = true;
    t.checkExpect(au.isAMatch(this.gameDeck), true);
    initData();
    t.checkExpect(au.isAMatch(this.gameDeck), false);
    clubQ.isFlipped = true;
    t.checkExpect(au.isAMatch(this.gameDeck), false);
    diamond2.isFlipped = true;
    t.checkExpect(au.isAMatch(this.gameDeck), false);
    initData();
    clubQ.isFlipped = true;
    spadeQ.isFlipped = true;
    t.checkExpect(au.isAMatch(this.gameDeck), true);
  }
  

  // tests for all matched
  void testAllMatched(Tester t) {
    initData();
    ArrayListUtils au = new ArrayListUtils();
    t.checkExpect(au.allMatched(this.gameDeck), false);
    t.checkExpect(au.allMatched(this.smallDeck), false);
    heart4.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), false);
    spadeK.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), false);
    clubA.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), false);
    diamondJ.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), false);
    club3.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), true);    
    initData();
    t.checkExpect(au.allMatched(this.smallDeck), false);
    clubA.isMatched = true;
    t.checkExpect(au.allMatched(this.smallDeck), false);
  }
  

  // tests for swap
  void testSwap(Tester t) {
    initData();
    ArrayListUtils au = new ArrayListUtils();
    t.checkExpect(smallDeck.get(1), this.diamondJ);
    t.checkExpect(smallDeck.get(3), this.clubA);
    au.swap(smallDeck, 1, 3);
    t.checkExpect(smallDeck.get(1), this.clubA);
    t.checkExpect(smallDeck.get(3), this.diamondJ);
    t.checkExpect(smallDeck.get(0), this.heart4);
    t.checkExpect(smallDeck.get(2), this.club3);
    t.checkExpect(smallDeck.get(4), this.spadeK);
    au.swap(smallDeck, 0, 3);
    au.swap(smallDeck, 4, 0);
    au.swap(smallDeck, 2, 1);
    t.checkExpect(smallDeck.get(0), this.spadeK);
    t.checkExpect(smallDeck.get(1), this.club3);
    t.checkExpect(smallDeck.get(2), this.clubA);
    t.checkExpect(smallDeck.get(3), this.heart4);
    t.checkExpect(smallDeck.get(4), this.diamondJ);
  }
  

  // tests for backflip
  void testBackflip(Tester t) {
    initData();
    ArrayListUtils au = new ArrayListUtils();
    spade6.isFlipped = true;
    heart4.isFlipped = true;
    club8.isFlipped = true;
    t.checkExpect(spade6.flip(), false);
    t.checkExpect(heart4.flip(), false);
    t.checkExpect(club8.flip(), false);
    au.backflip(gameDeck);
    t.checkExpect(spade6.isFlipped, false);
    t.checkExpect(heart4.isFlipped, false);
    t.checkExpect(club8.isFlipped, false);   
  }
  

  // tests for make scene
  void testMakeScene(Tester t) {
    initData();
    WorldScene gameOver = new WorldScene(1400, 700);
    gameOver.placeImageXY(new TextImage("OUT OF MOVES! ◉︵◉", 50, FontStyle.REGULAR, Color.black),
        700, 330);
    gameOver.placeImageXY(new TextImage("PRESS R TO RESTART", 30, FontStyle.REGULAR, Color.black),
        700, 400);
    WorldScene gameWon = new WorldScene(1400, 700);
    gameWon.placeImageXY(new TextImage("YOU WON! (✪‿✪)", 50, FontStyle.REGULAR, Color.black),
        700, 330);
    gameWon.placeImageXY(new TextImage(
        "PRESS R TO PLAY AGAIN", 30, FontStyle.REGULAR, Color.black), 700, 400);
    // lose the game 
    this.testWorld.moves = 0;
    t.checkExpect(this.testWorld.makeScene(), gameOver);
    // win the game
    this.testWorld.moves = 50;
    this.testWorld.score = 0;
    t.checkExpect(this.testWorld.makeScene(), gameWon);
    initData();
    this.heartK.isFlipped = true;
    WorldScene gameScene = new WorldScene(1400, 700);
    gameScene.placeImageXY(new TextImage("MATCH THE CARDS BY RANK AND"
        + " COLOR TO DECREASE THE SCORE!", 17, FontStyle.REGULAR, Color.BLACK), 310, 34);
    gameScene.placeImageXY(new TextImage("PRESS R TO RESTART THE GAME", 
        17, FontStyle.REGULAR, Color.BLACK), 161, 70);
    gameScene.placeImageXY(new TextImage("MOVES LEFT:" + Integer.toString(testWorld.moves),
        18, FontStyle.REGULAR, Color.BLACK), 1280, 35);
    gameScene.placeImageXY(new TextImage("SCORE:" + Integer.toString(testWorld.score),
        18, FontStyle.REGULAR, Color.BLACK), 1300, 65);
    WorldImage block1 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(227, 125, 161));
    WorldImage block2 = new RectangleImage(38, 55, OutlineMode.SOLID, new Color(200, 204, 255));
    WorldImage row1 = new BesideImage(block1, block2);
    WorldImage row2 = new BesideImage(block2, block1);
    WorldImage cardBack = new OverlayOffsetImage(new TextImage(
        "✿", 60, new Color(247, 170, 69)), -2, 3, new AboveImage(row1, row2));
    TextImage rank = new TextImage("K", 20, new Color(255, 0, 0));
    WorldImage blankCard = new RectangleImage(76, 110, OutlineMode.SOLID, new Color(250, 202, 221));
    WorldImage suit = new OverlayOffsetImage(
        new TextImage("♥", 35, new Color(255, 0, 0)), 8, -6, blankCard);
    WorldImage cardFront = new OverlayOffsetImage(rank, 25, 35, suit);
    gameScene.placeImageXY(cardBack, 70, 160);
    gameScene.placeImageXY(cardFront, 175, 160);
    // in-game scene
    t.checkExpect(this.twoCardWorld.makeScene(), gameScene);
  }


  // test for draw game end
  void testDrawGameEnd(Tester t) {
    initData();
    WorldScene gameOver = new WorldScene(1400, 700);
    gameOver.placeImageXY(new TextImage("OUT OF MOVES! ◉︵◉", 50, FontStyle.REGULAR, Color.black),
        700, 330);
    gameOver.placeImageXY(new TextImage("PRESS R TO RESTART", 30, FontStyle.REGULAR, Color.black),
        700, 400);
    WorldScene gameWon = new WorldScene(1400, 700);
    gameWon.placeImageXY(new TextImage("YOU WON! (✪‿✪)", 50, FontStyle.REGULAR, Color.black),
        700, 330);
    gameWon.placeImageXY(new TextImage(
        "PRESS R TO PLAY AGAIN", 30, FontStyle.REGULAR, Color.black), 700, 400);
    // lose the game 
    this.testWorld.moves = 0;
    t.checkExpect(this.testWorld.drawGameEnd(), gameOver);
    // win the game
    this.testWorld.moves = 50;
    this.testWorld.score = 0;
    t.checkExpect(this.testWorld.drawGameEnd(), gameWon);
  }


  // tests for on key event
  void testOnKeyEvent(Tester t) {
    initData();
    this.testWorld.score = 12;
    this.testWorld.moves = 29;
    this.testWorld.flipCount = 1;
    this.heart4.isMatched = true;
    this.spadeK.isFlipped = true;
    // press the "wrong" key
    testWorld.onKeyEvent("a");
    t.checkExpect(this.testWorld.score, 12);
    t.checkExpect(this.testWorld.moves, 29);
    t.checkExpect(this.testWorld.flipCount, 1);
    t.checkExpect(this.heart4.isMatched, true);
    t.checkExpect(this.spadeK.isFlipped, true);
    // press key r
    testWorld.onKeyEvent("r");
    t.checkExpect(this.testWorld.score, 26);
    t.checkExpect(this.testWorld.moves, 150);
    t.checkExpect(this.testWorld.flipCount, 0);
    t.checkExpect(this.heart4.isMatched, false);
    t.checkExpect(this.spadeK.isFlipped, false);
  }

  
  // tests for on mouse pressed
  void testOnMousePressed(Tester t) {
    initData();
    this.testGameWorld.flipCount = 0;
    this.testGameWorld.onMousePressed(new Posn(200, 200));
    t.checkExpect(this.testGameWorld.flipCount, 0);
  }
  

  // tests for on tick
  void testOnTick(Tester t) {
    initData();
    this.testWorld.tick = 12;
    this.testWorld.onTick();
    t.checkExpect(this.testWorld.tick, 13);
    // when tick = target
    this.club3.isFlipped = true;
    this.testWorld.target = 14;
    this.testWorld.onTick();
    t.checkExpect(this.testWorld.tick, 14);
    t.checkExpect(this.testWorld.freeze, false);
    t.checkExpect(this.testWorld.flipCount, 0);
    t.checkExpect(this.club3.isFlipped, false);
  }
  

  // **** BIG BANG ****
  void testBigBang(Tester t) {
    initData();
    ArrayListUtils au = new ArrayListUtils();
    au.shuffle(this.gameDeck);
    CardWorld world = new CardWorld(this.gameDeck);
    int worldWidth = 1400;
    int worldHeight = 700;
    double tickRate = .05;
    world.bigBang(worldWidth, worldHeight, tickRate);
  }

}

