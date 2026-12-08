package ecosystem;

import java.nio.file.*;
import java.io.*;
import java.util.*;

public final class World {
    final Random rng=new Random(21011);
    private final Random food=new Random(711);
    private final double supply;
    private final boolean crossover;
    private Tile[][] tiles;
    private final List<Creature> living=new ArrayList<>();
    private int turn, crosses;
    public int getRows(){ return tiles.length; }
    public int getCols(){ return tiles[0].length; }
    public Tile getTile(int r,int c){ return tiles[r][c]; }
    public int getTurn(){ return turn; }
    public int population(){ return living.size(); }
    public Creature best(){
        return Collections.max(living,Comparator.comparingInt(Creature::getEnergy));
    }
    private Creature create(String kind,String name,int r,int c,int energy,String dna){
        return switch(kind){
            case "Bird" -> new Bird(name,r,c,energy,dna);
            case "Fish" -> new Fish(name,r,c,energy,dna);
            case "Mammal" -> new Mammal(name,r,c,energy,dna);
            default -> throw new IllegalArgumentException(kind);
        };
    }
    private void add(Creature a){
        living.add(a);
        getTile(a.row,a.col).addCreature(a);
    }
    public World(double supply,boolean crossover,String champion) throws IOException {
        this.supply=supply;
        this.crossover=crossover;
        for(String line:Files.readAllLines(Path.of("data/initial-ecosystem.txt"))){
            if(line.isBlank() || line.strip().startsWith("#")) continue;
            Map<String,String> m=new HashMap<>();
            for(String entry:line.strip().split("\\s+")){
                String[] pair=entry.split("=",2);
                m.put(pair[0],pair[1]);
            }
            if(m.containsKey("rows")){
                tiles=new Tile[Integer.parseInt(m.get("rows"))][Integer.parseInt(m.get("cols"))];
                for(Tile[] row:tiles) Arrays.setAll(row,i->new Tile());
                continue;
            }
            for(int i=0;i<Integer.parseInt(m.getOrDefault("count","1"));i++){
                boolean seeded=champion!=null && living.size()%2==0;
                String dna=seeded?champion:champion==null && m.containsKey("dna")?
                    m.get("dna"):Creature.randomDna(rng);
                Creature a=create(m.get("species"),m.get("name")+living.size(),
                    i==0?Integer.parseInt(m.get("y")):rng.nextInt(getRows()),
                    i==0?Integer.parseInt(m.get("x")):rng.nextInt(getCols()),32,dna);
                a.championLine=seeded;
                add(a);
            }
        }
        grow();
    }
    private void grow(){
        for(Tile[] row:tiles) for(Tile t:row){
            t.plant |= food.nextDouble()<supply;
            t.prey |= food.nextDouble()<0.35*supply;
        }
    }
    private static int pay(Creature a){
        int share=a.energy/2;
        a.energy-=share;
        return share;
    }
    public void takeTurn(){
        turn++;
        grow();
        Collections.shuffle(living,rng);
        for(Creature a:living) a.takeTurn(this);
        living.removeIf(a->{
            if(a.energy>0) return false;
            getTile(a.row,a.col).removeCreature(a);
            return true;
        });
        // Pair eligible adults after movement. Each pays at most once.
        Set<Creature> paid=new HashSet<>();
        List<Creature> births=new ArrayList<>();
        for(Creature a:living){
            if(a.energy<a.reproductionThreshold() || !paid.add(a)) continue;
            String dna=a.getDna();
            int budget=pay(a);
            boolean lineage=a.championLine;
            if(crossover) for(Creature b:getTile(a.row,a.col).getCreatures()){
                if(b.getClass()!=a.getClass() || b.energy<b.reproductionThreshold() || !paid.add(b)) continue;
                int cut=1+rng.nextInt(dna.length()-1);
                dna=dna.substring(0,cut)+b.getDna().substring(cut);
                budget+=pay(b);
                lineage|=b.championLine;
                crosses++;
                break;
            }
            Creature child=create(a.getClass().getSimpleName(),"T"+turn+"-"+births.size(),
                a.row,a.col,budget,Creature.mutate(dna,0.05,rng));
            child.championLine=lineage;
            births.add(child);
        }
        births.forEach(this::add);
    }
    public static final String HEADER="turn,population,avgSpeed,avgDiet,avgThreshold,avgMetabolism,avgDigestion,crosses,championLine";
    public double[] stats(){
        double[] s={turn,living.size(),0,0,0,0,0,crosses,0};
        for(Creature a:living){
            s[2]+=a.speed(); s[3]+=a.dietPreference(); s[4]+=a.reproductionThreshold();
            s[5]+=a.metabolism(); s[6]+=a.digestion();
            if(a.championLine) s[8]++;
        }
        for(int i=2;i<=6;i++) s[i]/=Math.max(1,living.size());
        return s;
    }
    public static String csv(double[] s){
        return String.format(Locale.ROOT,"%.0f,%.0f,%.4f,%.4f,%.4f,%.4f,%.4f,%.0f,%.0f%n",
            s[0],s[1],s[2],s[3],s[4],s[5],s[6],s[7],s[8]);
    }
    public void save() throws IOException {
        Files.writeString(Path.of("best.csv"),"dna\n"+best().getDna()+"\n");
    }
    public static String load() throws IOException {
        List<String> lines=Files.readAllLines(Path.of("best.csv"));
        if(lines.size()!=2 || !lines.get(1).matches("[0-9]{6}")) throw new IOException("Invalid best.csv");
        return lines.get(1);
    }
}
