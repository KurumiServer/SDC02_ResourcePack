import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.Map;

// Run from mockup/ with JDK 25 and Noto Sans CJK JP. Only the exported pack is needed at runtime.
class Render {
    static final String FONT = "pack/assets/sdc02/textures/font/";
    static final int GOLD = 0xffd57a, MINT = 0x8affde, WHITE = 0xfff6e6, DIM = 0xc6beda;
    static final int FLAG = 10;
    static final Map<Integer,String> BOARD = Map.of(
        1,"iron_sword", 3,"shield", 5,"shield", 9,"iron_sword",
        FLAG,"yellow_banner", 17,"bow", 19,"bow");
    final BufferedImage canvas = new BufferedImage(630,396,BufferedImage.TYPE_INT_ARGB);
    final Graphics2D g = canvas.createGraphics();
    final BufferedImage mini = ImageIO.read(new File(FONT+"mini.png"));

    Render() throws IOException {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }
    void rect(int x,int y,int w,int h,int rgb) {
        g.setColor(new Color(rgb));
        g.fillRect(x,y,w,h);
    }
    void label(int x,int baseline,String text,int size,int rgb) {
        Font font = new Font("Noto Sans CJK JP",Font.PLAIN,size);
        if (font.canDisplayUpTo(text) >= 0) throw new IllegalStateException("Missing font for "+text);
        g.setFont(font);
        g.setColor(new Color(rgb));
        g.drawString(text,x,baseline);
    }
    void icon(String name,int x,int y,int size) throws IOException {
        var image = ImageIO.read(new File("source/icons/"+name+".png"));
        g.drawImage(image,x,y,size,size,null);
    }
    void bonus(int x,int y,String value) {
        // Mini's first row holds digits, the second starts with +/-.
        rect(x,y,2+5*value.length(),9,0x101427);
        int left=x+1;
        for(char c:value.toCharArray()) {
            int index="0123456789+-".indexOf(c);
            int width=index<10?4:5;
            for(int j=0;j<7;j++) for(int i=0;i<width;i++)
                if(mini.getRGB(index%10*5+i,index/10*7+j)>>>24 != 0)
                    rect(left+i,y+1+j,1,1,MINT);
            left+=width+1;
        }
    }
    void slot(int x,int y,String unit,boolean selected,boolean adjacent) throws IOException {
        String frame=selected?"selected":adjacent?(unit==null?"range":"buff"):unit==null?"empty":"normal";
        g.drawImage(ImageIO.read(new File("source/frames/"+frame+".png")),x,y,null);
        if(unit==null) return;
        icon(unit,x+10,y+3,32);
        if(adjacent) bonus(x+32,y+26,"+4");
    }
    void draw() throws IOException {
        // Six transparent rows at the bottom complete the last 18px font slice.
        rect(0,0,630,390,0x121020);
        rect(0,0,630,36,0x302644);
        rect(0,0,630,2,GOLD);
        label(14,25,"戦闘準備",19,WHITE);
        label(123,24,"ROUND   03 / 05",15,DIM);
        label(466,24,"12 G",16,GOLD);
        label(542,24,"操作方法",15,DIM);

        rect(0,42,416,68,0x30283e);
        label(14,61,"ショップ",15,WHITE);
        label(328,61,"更新   1 G",14,GOLD);
        String[] items={"shield","bow","iron_sword","yellow_banner"};
        String[] names={"盾兵","弓兵","剣士","旗手"};
        for(int i=0;i<4;i++) {
            int x=14+98*i;
            rect(x,68,94,34,0x493d60);
            icon(items[i],x+4,69,32);
            label(x+46,82,names[i],14,WHITE);
            label(x+46,98,"2 G",13,GOLD);
        }

        rect(0,116,416,158,0x211e34);
        label(14,136,"編成",16,WHITE);
        label(181,135,"▲ 敵陣側",13,DIM);
        label(330,135,"出撃  7 / 7",14,MINT);
        for(int i=0;i<21;i++) {
            int col=i%7, row=i/7;
            boolean adjacent=Math.abs(row-FLAG/7)+Math.abs(col-FLAG%7)==1;
            slot(14+56*col,143+42*row,BOARD.get(i),i==FLAG,adjacent);
        }

        rect(0,280,416,68,0x252239);
        label(14,299,"控え",15,WHITE);
        for(int i=0;i<4;i++) slot(14+i*56,304,i<2?items[i]:null,false,false);
        label(259,329,"同じ駒を３体で合成",14,DIM);

        rect(422,42,208,306,0x30283e);
        rect(422,42,208,2,GOLD);
        label(436,64,"キャラ詳細",15,WHITE);
        label(566,64,"選択中",15,GOLD);
        rect(434,72,184,82,0x493d60);
        icon(BOARD.get(FLAG),494,81,64);
        label(436,181,"旗手",20,GOLD);
        label(581,180,"支援",15,DIM);
        rect(434,193,184,1,0x685681);
        label(436,216,"HP  90",16,WHITE);
        label(529,216,"攻撃   6",16,WHITE);
        label(436,250,"鼓舞",17,MINT);
        label(436,274,"上下左右の味方の",16,WHITE);
        label(436,296,"攻撃力を４上げる",16,WHITE);
        rect(434,310,184,28,0x204142);
        label(447,330,"効果対象　３体",15,MINT);

        rect(0,354,630,36,0x302644);
        label(14,378,"◆ 選択中",15,GOLD);
        label(115,378,"■ 攻撃 +4",15,MINT);
        label(226,378,"□ 支援範囲（空き）",15,0x81cfc1);
        label(543,378,"戦闘開始",15,0x9992ac);
        g.dispose();
    }
    public static void main(String[] args) throws IOException {
        Render r=new Render();
        r.draw();
        ImageIO.write(r.canvas,"png",new File(FONT+"mockup.png"));
    }
}
