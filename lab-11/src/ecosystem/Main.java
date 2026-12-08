package ecosystem;
import java.nio.file.*;
import java.io.*;

public class Main {
    private static World run(String file,double food,boolean cross,String dna) throws IOException {
        World w=new World(food,cross,dna);
        try(BufferedWriter out=Files.newBufferedWriter(Path.of(file+".csv"))){
            out.write(World.HEADER+"\n");
            for(int i=0;i<=600;i++){
                if(i>0) w.takeTurn();
                out.write(World.csv(w.stats()));
            }
        }
        if(w.population()>0) System.out.println(file+" best: "+w.best().describe());
        return w;
    }
    public static void main(String[] args) throws IOException {
        World base=run("evolution",0.20,false,null);
        base.save();
        run("scarce",0.08,false,null);
        run("crossover",0.20,true,null);
        run("reload",0.20,false,World.load());
    }
}
