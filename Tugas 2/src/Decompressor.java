import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Decompressor {
    public static void decompressZipFile(String zipFileName, String extractDir, PrintWriter logWriter)
            throws IOException {
        try (FileInputStream fis = new FileInputStream(zipFileName);
                BufferedInputStream bis = new BufferedInputStream(fis);
                ZipInputStream zis = new ZipInputStream(bis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String fileName = entry.getName();
                Path outputPath = Paths.get(extractDir, fileName);

                logWriter.println("Mengekstrak: " + fileName);
                Files.createDirectories(outputPath.getParent());

                try (FileOutputStream fos = new FileOutputStream(outputPath.toFile());
                        BufferedOutputStream bos = new BufferedOutputStream(fos)) {

                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        bos.write(buffer, 0, len);
                    }
                }

                System.out.println("Diekstrak: " + fileName);
                zis.closeEntry();
            }

            logWriter.println("Dekompresi selesai. File diekstrak ke: " + extractDir);
        }
    }
}