
package Structures;

import Modele.QuoridorModele;
import java.io.*;

public class Gamefile implements Serializable {
  public QuoridorModele modele;
  public String player1Name, player2Name;
  public int p1AICode, p2AICode; // -1 means player and everything else is for AI ;

  private static final long serialVersionUID = 6969;

  public Gamefile(String p1Name, String p2Name, int p1code, int p2code, boolean p1GoesFirst) {
    this.modele = new QuoridorModele(p1code != -1, p2code != -1);
    this.player1Name = p1Name;
    this.player2Name = p2Name;
    this.p1AICode = p1code;
    this.p2AICode = p2code;
    if (!p1GoesFirst)
      this.modele.setWhoseTurn(2);

  }

  public void save(String filename) {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
      oos.writeObject(this);
      System.out.println("Game saved to " + filename);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static Gamefile load(String filename) {
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
      return (Gamefile) ois.readObject();
    } catch (Exception e) {
      // e.printStackTrace();
      return null;
    }
  }
}
