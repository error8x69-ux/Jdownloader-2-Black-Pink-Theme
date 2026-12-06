import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.regex.*;

class RecolorTheme {
  public static void main(String[] args) throws Exception {
    Path source=Paths.get(args[0]), output=Paths.get(args[1]);
    int pictures=0, xmls=0;
    try(ZipFile zip=new ZipFile(source.toFile()); ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(output))) {
      for(Enumeration<? extends ZipEntry> entries=zip.entries(); entries.hasMoreElements();) {
        ZipEntry entry=entries.nextElement();
        byte[] bytes=Compat.readAll(zip.getInputStream(entry));
        String name=entry.getName();
        if(name.endsWith(".xml")) {
          String xml=new String(bytes,java.nio.charset.StandardCharsets.UTF_8);
          Matcher matcher=Pattern.compile("<color\\b[^>]*>").matcher(xml);
          StringBuffer result=new StringBuffer();
          while(matcher.find()) {
            String tag=matcher.group();
            String color=tag.contains("FOREGROUND") ? "#FF0046" : "#000000";
            tag=tag.replaceAll("value=\"[^\"]*\"", "value=\""+color+"\"");
            matcher.appendReplacement(result,Matcher.quoteReplacement(tag));
          }
          matcher.appendTail(result);
          xml=result.toString();
          Matcher objects=Pattern.compile("<object class=\"javax.swing.plaf.ColorUIResource\"[^>]*>.*?</object>",Pattern.DOTALL).matcher(xml);
          StringBuffer objectResult=new StringBuffer();
          while(objects.find()) {
            String object=objects.group();
            String opening=object.substring(0,object.indexOf('>')+1);
            boolean foreground=opening.toLowerCase(Locale.ROOT).contains("text")||opening.toLowerCase(Locale.ROOT).contains("foreground");
            String replacement=opening+(foreground?"<int>255</int><int>0</int><int>70</int>":"<int>0</int><int>0</int><int>0</int>")+"</object>";
            objects.appendReplacement(objectResult,Matcher.quoteReplacement(replacement));
          }
          objects.appendTail(objectResult);xml=objectResult.toString();
          int comboStart=xml.indexOf("<style id=\"comboBox\">");
          int comboEnd=xml.indexOf("</style>",comboStart);
          if(comboStart>=0 && comboEnd>comboStart) {
            String combo=xml.substring(comboStart,comboEnd).replace("blackeye/images/border.png","blackeye/images/comboOutline.png").replace("blackeye/images/border_locked.png","blackeye/images/comboOutline.png");
            xml=xml.substring(0,comboStart)+combo+xml.substring(comboEnd);
          }
          xml=xml.replaceAll("(<state(?:\\s[^>]*)?>)", "$1<color type=\"FOREGROUND\" value=\"#FF0046\" /><color type=\"TEXT_FOREGROUND\" value=\"#FF0046\" />");
          bytes=xml.getBytes(java.nio.charset.StandardCharsets.UTF_8); xmls++;
        } else if(name.endsWith(".png")) {
          BufferedImage original=ImageIO.read(new ByteArrayInputStream(bytes));
          if(original!=null) {
            BufferedImage recolored=new BufferedImage(original.getWidth(),original.getHeight(),BufferedImage.TYPE_INT_ARGB);
            String base=name.substring(name.lastIndexOf('/')+1).toLowerCase(Locale.ROOT);
            boolean glyph=base.startsWith("arrow")||base.contains("icon")||base.contains("check")||base.contains("radio")||base.startsWith("splitpanearrow")||base.contains("thumb")||base.startsWith("slider");
            for(int y=0;y<original.getHeight();y++) for(int x=0;x<original.getWidth();x++) {
              int argb=original.getRGB(x,y), a=argb>>>24;
              int rgb=0;
              if(glyph) rgb=0xff0046;
              // Keep focused and selected controls distinguishable with a pink edge.
              else if((base.contains("hover")||base.contains("selected")||base.contains("focused")) && (x==1||y==1||x==original.getWidth()-2||y==original.getHeight()-2)) rgb=0x6b001d;
              recolored.setRGB(x,y,(a<<24)|rgb);
            }
            boolean inactiveTab=(base.startsWith("tabbedpanetab_")||base.equals("tabbedpanetab.png")||base.startsWith("tabbedpanetabbottom"))&&!base.contains("selected");
            boolean popup=base.startsWith("popupmenubackground");
            if(inactiveTab||popup) outline(recolored);
            if(base.startsWith("checkbox")||base.startsWith("radiobutton")||base.startsWith("focus_checkbox")||base.startsWith("focus_radiobutton")) {
              recolored=selectionControl(original.getWidth(),original.getHeight(),base);
            }
            if(base.equals("border.png")) {
              BufferedImage combo=new BufferedImage(original.getWidth(),original.getHeight(),BufferedImage.TYPE_INT_ARGB);
              java.awt.Graphics2D graphics=combo.createGraphics();graphics.setColor(java.awt.Color.BLACK);graphics.fillRect(0,0,combo.getWidth(),combo.getHeight());graphics.dispose();
              outline(combo);
              ByteArrayOutputStream comboData=new ByteArrayOutputStream();ImageIO.write(combo,"png",comboData);
              ZipEntry comboEntry=new ZipEntry(name.substring(0,name.lastIndexOf('/')+1)+"comboOutline.png");comboEntry.setTime(0);out.putNextEntry(comboEntry);out.write(comboData.toByteArray());out.closeEntry();
            }
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            ImageIO.write(recolored,"png",data); bytes=data.toByteArray(); pictures++;
          }
        }
        ZipEntry outputEntry=new ZipEntry(name);outputEntry.setTime(entry.getTime());out.putNextEntry(outputEntry);out.write(bytes);out.closeEntry();
      }
    }
    System.out.println("Recolored "+xmls+" XML resources and "+pictures+" theme images.");
  }
  static void outline(BufferedImage image) {
    java.awt.Graphics2D graphics=image.createGraphics();
    graphics.setColor(new java.awt.Color(255,0,70));
    graphics.drawRoundRect(2,2,image.getWidth()-5,image.getHeight()-5,4,4);
    graphics.dispose();
  }
  static BufferedImage selectionControl(int width,int height,String name) {
    BufferedImage image=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
    if(name.equals("checkboxborder.png")) return image;
    java.awt.Graphics2D g=image.createGraphics();
    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
    boolean radio=name.contains("radio"), selected=name.contains("selected"), icon=name.contains("icon");
    boolean focus=name.startsWith("focus_");
    java.awt.Color pink=new java.awt.Color(255,0,70,name.contains("disabled")?110:255);
    if(focus) {
      g.setColor(pink);g.setStroke(new java.awt.BasicStroke(1f,0,0,1f,new float[]{1f,2f},0));
      if(radio)g.drawOval(1,1,width-3,height-3);else g.drawRoundRect(1,1,width-3,height-3,3,3);
    } else {
      int left=icon?2:4, top=icon?2:4, size=icon?11:12;
      g.setColor(java.awt.Color.BLACK);
      if(radio)g.fillOval(left,top,size,size);else g.fillRoundRect(left,top,size,size,2,2);
      g.setColor(pink);g.setStroke(new java.awt.BasicStroke(1f));
      if(radio) {
        g.drawOval(left,top,size,size);
        if(selected)g.fillOval(left+3,top+3,size-5,size-5);
      } else {
        if(selected)g.fillRoundRect(left,top,size,size,2,2);
        else g.drawRoundRect(left,top,size,size,2,2);
        if(selected) {
          g.setColor(java.awt.Color.BLACK);g.setStroke(new java.awt.BasicStroke(2f,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND));
          g.drawPolyline(new int[]{left+3,left+5,left+10},new int[]{top+6,top+9,top+3},3);
        }
      }
    }
    g.dispose();return image;
  }
}
