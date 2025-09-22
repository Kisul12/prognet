import java.io.*;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Compressor {
    public static void compressLogFiles(List<Path> files, String zipFileName, PrintWriter logWriter)
            throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFileName);
                BufferedOutputStream bos = new BufferedOutputStream(fos);
                ZipOutputStream zos = new ZipOutputStream(bos)) {

            for (Path filePath : files) {
                String fileName = filePath.getFileName().toString();
                logWriter.println("Mengompresi: " + fileName);

                try (FileInputStream fis = new FileInputStream(filePath.toFile());
                        BufferedInputStream bis = new BufferedInputStream(fis)) {

                    ZipEntry entry = new ZipEntry(fileName);
                    zos.putNextEntry(entry);

                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = bis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }

                    zos.closeEntry();
                    System.out.println("Ditambahkan ke ZIP: " + fileName);
                }
            }

            logWriter.println("File ZIP dibuat: " + zipFileName + " dengan " + files.size() + " file.");
        }
    }
}
