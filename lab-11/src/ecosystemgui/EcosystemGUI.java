package ecosystemgui;

import ecosystem.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class EcosystemGUI extends JPanel {
    private World world;
    private final GridPanel grid=new GridPanel();
    private final JTextArea info=new JTextArea(20,28);
    private final JLabel status=new JLabel();
    private final JButton play=new JButton("Play");
    private final JCheckBox cross=new JCheckBox("Crossover");
    private final Timer timer=new Timer(180,e->step());
    private final ArrayList<double[]> history=new ArrayList<>();
    private int row=2,col=5;
    private final JPanel chart=new JPanel(){
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            int h=getHeight()-36, n=history.size();
            double peak=history.stream().mapToDouble(s->s[1]).max().orElse(1);
            for(int j=1;j<=2;j++){
                g.setColor(j==1?new Color(15,103,130):new Color(182,74,23));
                g.drawString(j==1?"Population  0 to "+(int)peak:"Mean speed  0 to 4",20+200*(j-1),18);
                double scale=h/(j==1?Math.max(1,peak):4);
                for(int i=1;i<n;i++){
                    double dx=(getWidth()-40.0)/(n-1);
                    g.drawLine(20+(int)((i-1)*dx),26+h-(int)(history.get(i-1)[j]*scale),
                        20+(int)(i*dx),26+h-(int)(history.get(i)[j]*scale));
                }
            }
        }
    };
    public EcosystemGUI() throws IOException {
        super(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton next=new JButton("Step"),reset=new JButton("Reset"),
            save=new JButton("Save best genome"),load=new JButton("Load genome");
        for(Component c:new Component[]{next,play,reset,cross,save,load,status}) bar.add(c);
        add(bar,BorderLayout.NORTH);
        add(grid,BorderLayout.CENTER);
        info.setEditable(false);
        info.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));
        info.setMargin(new Insets(12,12,12,12));
        add(new JScrollPane(info),BorderLayout.EAST);
        chart.setPreferredSize(new Dimension(800,155));
        chart.setBackground(Color.WHITE);
        add(chart,BorderLayout.SOUTH);
        next.addActionListener(e->step());
        play.addActionListener(e->{
            if(timer.isRunning()) pause();
            else { timer.start(); play.setText("Pause"); }
        });
        reset.addActionListener(e->restart(false));
        cross.addActionListener(e->restart(false));
        load.addActionListener(e->restart(true));
        save.addActionListener(e->{
            pause();
            if(world.population()==0){ status.setText("No survivors"); return; }
            try { world.save(); status.setText("Saved "+world.best().getDna()); }
            catch(IOException ex){ error(ex); }
        });
        start(null);
    }
    private void pause(){ timer.stop(); play.setText("Play"); }
    private void error(Exception ex){ pause(); JOptionPane.showMessageDialog(this,ex.getMessage()); }
    private void restart(boolean load){
        pause();
        try { start(load?World.load():null); }
        catch(Exception ex){ error(ex); }
    }
    private void start(String dna) throws IOException {
        world=new World(.20,cross.isSelected(),dna);
        history.clear();
        grid.setWorld(world,this::select);
        Files.writeString(Path.of("live.csv"),World.HEADER+"\n");
        record();
    }
    private void step(){
        world.takeTurn();
        try { record(); } catch(IOException ex){ error(ex); }
        if(world.population()==0) pause();
    }
    private void record() throws IOException {
        double[] s=world.stats();
        history.add(s);
        Files.writeString(Path.of("live.csv"),World.csv(s),StandardOpenOption.APPEND);
        status.setText("Turn "+world.getTurn()+"    Animals "+world.population());
        select(row,col);
        chart.repaint();
    }
    private void select(int r,int c){
        row=r; col=c;
        grid.refresh(world,r,c);
        Tile t=world.getTile(r,c);
        info.setText("TILE  ("+r+", "+c+")\nPlants "+(t.plant?1:0)+"    Prey "+(t.prey?1:0)+"\n");
        for(Creature a:t.getCreatures()){
            info.append("\n"+a.getClass().getSimpleName()+"   DNA "+a.getDna()+"\nEnergy       "+a.getEnergy()+
                "\nSpeed        "+a.speed()+" hops\nDiet         "+a.dietPreference()+
                (a.dietPreference()<5?" plants":" prey")+"\nThreshold    "+a.reproductionThreshold()+
                "\nMetabolism   "+a.metabolism()+"\nDigestion    "+a.digestion()+"\nUpkeep       "+a.upkeep()+"\n");
        }
        info.setCaretPosition(0);
    }
    private static void layoutTree(Container p){
        p.doLayout();
        for(Component c:p.getComponents()) if(c instanceof Container child) layoutTree(child);
    }
    private void capture() throws IOException {
        for(int i=0;i<100;i++) step();
        for(int i=0;i<world.getRows()*world.getCols();i++){
            int r=i/world.getCols(),c=i%world.getCols();
            if(world.getTile(r,c).getCreatures().size()==1){
                ((JButton)grid.getComponent(i)).doClick(0);
                break;
            }
        }
        setSize(1130,730);
        layoutTree(this);
        BufferedImage image=new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        printAll(g);
        g.dispose();
        ImageIO.write(image,"png",new File("sidebar.png"));
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try {
                EcosystemGUI panel=new EcosystemGUI();
                if(args.length>0 && args[0].equals("--capture")){ panel.capture(); return; }
                JFrame f=new JFrame("Lab 11 | The Evolving Ecosystem");
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                f.setContentPane(panel);
                f.setSize(1130,730);
                f.setLocationRelativeTo(null);
                f.setVisible(true);
            } catch(IOException e){ throw new UncheckedIOException(e); }
        });
    }
}
