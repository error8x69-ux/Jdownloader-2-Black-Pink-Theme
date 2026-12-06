import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
class ProgressColor {
 static byte[] patch(byte[] original) throws Exception {
  DataInputStream in=new DataInputStream(new ByteArrayInputStream(original));ByteArrayOutputStream data=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(data);
  out.writeInt(in.readInt());out.writeInt(in.readInt());int count=in.readUnsignedShort();out.writeShort(count+7);String[] strings=new String[count];
  for(int i=1;i<count;i++){
   int tag=in.readUnsignedByte();out.writeByte(tag);
   if(tag==1){strings[i]=in.readUTF();out.writeUTF(strings[i]);continue;}
   int size;switch(tag){case 3:case 4:case 9:case 10:case 11:case 12:case 17:case 18:size=4;break;case 5:case 6:size=8;break;case 7:case 8:case 16:case 19:case 20:size=2;break;case 15:size=3;break;default:throw new IOException("CP "+tag);}
   out.write(Compat.readN(in,size));if(tag==5||tag==6)i++;
  }
  out.writeByte(1);out.writeUTF("java/awt/Color");out.writeByte(7);out.writeShort(count);
  out.writeByte(1);out.writeUTF("<init>");out.writeByte(1);out.writeUTF("(I)V");
  out.writeByte(12);out.writeShort(count+2);out.writeShort(count+3);
  out.writeByte(10);out.writeShort(count+1);out.writeShort(count+4);
  out.writeByte(3);out.writeInt(0xff0046);
  out.write(Compat.readN(in,6));int interfaces=in.readUnsignedShort();out.writeShort(interfaces);out.write(Compat.readN(in,interfaces*2));
  int fields=in.readUnsignedShort();out.writeShort(fields);
  for(int i=0;i<fields;i++){out.write(Compat.readN(in,6));attrs(in,out,strings,false,count);}
  int methods=in.readUnsignedShort();out.writeShort(methods);int changed=0;
  for(int i=0;i<methods;i++){
   int access=in.readUnsignedShort(),name=in.readUnsignedShort(),desc=in.readUnsignedShort();
   out.writeShort(access);out.writeShort(name);out.writeShort(desc);
   boolean target="getDefaultForeground".equals(strings[name])&&"()Ljava/awt/Color;".equals(strings[desc]);
   attrs(in,out,strings,target,count);if(target)changed++;
  }
  out.write(Compat.readAll(in));if(changed!=1)throw new IOException("Expected one method: "+changed);return data.toByteArray();
 }
 static void attrs(DataInputStream in,DataOutputStream out,String[] strings,boolean target,int cp)throws Exception{
  int n=in.readUnsignedShort();out.writeShort(n);
  for(int j=0;j<n;j++){
   int name=in.readUnsignedShort(),len=in.readInt();byte[] attr=Compat.readN(in,len);out.writeShort(name);
   if(target&&"Code".equals(strings[name])){
    DataInputStream codeInput=new DataInputStream(new ByteArrayInputStream(attr));
    codeInput.readUnsignedShort();int locals=codeInput.readUnsignedShort();int codeLength=codeInput.readInt();byte[] code=Compat.readN(codeInput,codeLength);
    boolean stock=codeLength==8&&code[0]==0x2a&&(code[1]&255)==0xb6&&(code[4]&255)==0xb8&&(code[7]&255)==0xb0;
    boolean themed=codeLength==11&&(code[0]&255)==0xbb&&code[3]==0x59&&(code[4]&255)==0x13&&(code[7]&255)==0xb7&&(code[10]&255)==0xb0;
    if(locals!=1||(!stock&&!themed))throw new IOException("Unsupported progress renderer version; no installed files were changed.");
    out.writeInt(23);out.writeShort(3);out.writeShort(1);out.writeInt(11);
    out.writeByte(0xbb);out.writeShort(cp+1);out.writeByte(0x59);out.writeByte(0x13);out.writeShort(cp+6);
    out.writeByte(0xb7);out.writeShort(cp+5);out.writeByte(0xb0);out.writeShort(0);out.writeShort(0);
   }else{out.writeInt(len);out.write(attr);}
  }
 }
 public static void main(String[] args)throws Exception{
  int patched=0;
  try(ZipFile zip=new ZipFile(args[0]);ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Paths.get(args[1])))){
   for(java.util.Enumeration<? extends ZipEntry> entries=zip.entries();entries.hasMoreElements();){
    ZipEntry entry=entries.nextElement();byte[] bytes=Compat.readAll(zip.getInputStream(entry));
    if(entry.getName().equals("org/appwork/swing/exttable/columns/ExtProgressColumn.class")){bytes=patch(bytes);patched++;}
    ZipEntry outputEntry=new ZipEntry(entry.getName());outputEntry.setTime(entry.getTime());out.putNextEntry(outputEntry);out.write(bytes);out.closeEntry();
   }
  }
  if(patched!=1)throw new IOException("Expected one class");System.out.println("Progress text set to #FF0046.");
 }
}
