import java.io.*;
final class Compat {
 static byte[] readAll(InputStream input) throws IOException {
  ByteArrayOutputStream data=new ByteArrayOutputStream();byte[] buffer=new byte[16384];int count;
  while((count=input.read(buffer))!=-1)data.write(buffer,0,count);
  return data.toByteArray();
 }
 static byte[] readN(DataInputStream input,int size)throws IOException {
  byte[] bytes=new byte[size];input.readFully(bytes);return bytes;
 }
}
