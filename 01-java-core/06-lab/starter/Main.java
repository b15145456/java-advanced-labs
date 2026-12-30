import java.nio.file.*;
import java.io.*;
import java.util.*;
public class Main {
    static Optional<String> readFirstStatus(Path path) throws IOException {throw new UnsupportedOperationException("TODO");}
    public static void main(String[] args) throws Exception {
        Path file=Files.createTempFile("status",".txt");
        try{
            Files.writeString(file,"\n RUN \nSTOP");if(!readFirstStatus(file).equals(Optional.of("RUN")))throw new AssertionError();
            Files.writeString(file," \n");if(readFirstStatus(file).isPresent())throw new AssertionError();
            Files.writeString(file,"STOP\nBROKEN");if(!readFirstStatus(file).equals(Optional.of("STOP")))throw new AssertionError();
            Files.writeString(file,"BROKEN\nRUN");try{readFirstStatus(file);throw new AssertionError("expected invalid");}catch(IllegalArgumentException expected){}
        }finally{Files.deleteIfExists(file);}
        try{readFirstStatus(file);throw new AssertionError("expected IO");}catch(IOException expected){}
        System.out.println("PASS");
    }
}
