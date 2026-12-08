/*
 * Six decimal digits, indexed from zero.
 * 0 speed: 0-2, 3-5, 6-7, 8-9 allow 1, 2, 3, 4 hops respectively.
 * 1 diet: 0-4 choose plants first, 5-9 choose prey first.
 * 2-3 threshold: decimal energy required to breed, minimum 10.
 * 4 metabolism: 1 + digit / 3 (integer), plus one per allowed hop
 *   and one per actual hop. Higher maintenance improves digestion.
 * 5 digestion: adds digit / 3 energy per meal, costs digit / 4 per turn.
 */
package ecosystem;
import java.util.Random;

public abstract class Creature implements TurnTaker {
    private final String dna;
    final String name;
    int row, col, energy, age;
    boolean championLine;
    Creature(String name, int r, int c, int energy, String dna) {
        if (!dna.matches("[0-9]{6}")) throw new IllegalArgumentException("Invalid DNA: " + dna);
        this.name=name; row=r; col=c; this.energy=energy; this.dna=dna;
    }
    public String getDna() { return dna; }
    public int getEnergy() { return energy; }
    private int digit(int i) { return dna.charAt(i)-'0'; }
    public int speed() { return digit(0)<3?1:digit(0)<6?2:digit(0)<8?3:4; }
    public int dietPreference() { return digit(1); }
    public int reproductionThreshold() { return Math.max(10,10*digit(2)+digit(3)); }
    public int metabolism() { return 1+digit(4)/3; }
    public int digestion() { return digit(5); }
    public int upkeep() { return metabolism()+speed()+digestion()/4; }
    public static String randomDna(Random rng) {
        return mutate("000000",1,rng);
    }
    public static String mutate(String dna, double rate, Random rng) {
        if (!(rate>=0 && rate<=1)) throw new IllegalArgumentException("Mutation rate");
        char[] result=dna.toCharArray();
        for(int i=0;i<result.length;i++)
            if(rng.nextDouble()<rate) result[i]=(char)('0'+rng.nextInt(10));
        return new String(result);
    }
    public char symbol() { return getClass().getSimpleName().charAt(0); }
    public String describe() { return name+" DNA "+dna+" energy "+energy; }
    public void takeTurn(World w) {
        if(++age>80) { energy=0; return; }
        energy-=upkeep();
        if(energy<=0) return;
        Tile t=w.getTile(row,col);
        for(int i=0;i<speed() && !t.plant && !t.prey;i++) {
            if(--energy<=0) return;
            t.removeCreature(this);
            int d=w.rng.nextInt(4);
            row=Math.floorMod(row+(d==0?1:d==1?-1:0),w.getRows());
            col=Math.floorMod(col+(d==2?1:d==3?-1:0),w.getCols());
            t=w.getTile(row,col);
            t.addCreature(this);
        }
        if(t.plant || t.prey) {
            boolean meat=t.prey && (!t.plant || dietPreference()>=5);
            if(meat) t.prey=false; else t.plant=false;
            energy+=(meat?15:11)+metabolism()+digestion()/3;
        }
    }
}
