import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LogBackupApp {
    private static final String INPUT_DIR = "logs";
    private static final String ZIP_FILE = "backup_logs.zip";
    private static final String LOG_FILE = "backup_process.log";
    private static final String EXTRACT_DIR = "extracted_logs";

    public static void main(String[] args) {
        PrintWriter logWriter = null;
        Scanner scanner = new Scanner(System.in);

        try {
            // log writer
            logWriter = new PrintWriter(new FileWriter(LOG_FILE, true)); // Append mode
            logWriter.println("=== Log Backup App Dimulai - " + new java.util.Date() + " ===");

            // Loop untuk menampilkan menu
            boolean continueProgram = true;
            while (continueProgram) {
                // Tampilkan menu
                System.out.println("\n=== Menu Log Backup App ===");
                System.out.println("1. Kompresi");
                System.out.println("2. Dekompresi");
                System.out.println("0. Keluar");
                System.out.print("Pilih operasi (0, 1, atau 2): ");

                int choice = scanner.nextInt();
                scanner.nextLine();

                String operation = null;
                switch (choice) {
                    case 1 -> operation = "compress";
                    case 2 -> operation = "decompress";
                    case 0 -> {
                        continueProgram = false;
                        logWriter.println("Program dihentikan.");
                        System.out.println("Terima kasih! Program selesai.");
                    }
                    default -> {
                        logWriter.println("Pilihan tidak valid: " + choice);
                        System.out.println("Pilihan tidak valid. Silakan coba lagi.");
                        continue;
                    }
                }

                if (continueProgram && operation != null) {
                    long operationStartTime = System.nanoTime();

                    if ("compress".equals(operation)) {
                        Path inputPath = Paths.get(INPUT_DIR);
                        if (!Files.exists(inputPath)) {
                            Files.createDirectory(inputPath);
                            logWriter.println("Direktori input '" + INPUT_DIR + "' dibuat.");
                            System.out.println(
                                    "Direktori input '" + INPUT_DIR + "' dibuat. Tambahkan file .log untuk testing.");
                            continue;
                        }

                        List<Path> logFiles = new ArrayList<>();
                        try (var files = Files.list(inputPath)) {
                            files.filter(path -> path.toString().endsWith(".log"))
                                    .forEach(logFiles::add);
                        }

                        if (logFiles.isEmpty()) {
                            logWriter.println("Tidak ada file .log ditemukan di '" + INPUT_DIR + "'.");
                            System.out.println("Tidak ada file .log ditemukan. Tambahkan file untuk testing.");
                            continue;
                        }

                        // Panggil Fungsi Compressor
                        Compressor.compressLogFiles(logFiles, ZIP_FILE, logWriter);
                    } else if ("decompress".equals(operation)) {
                        Path zipPath = Paths.get(ZIP_FILE);
                        if (!Files.exists(zipPath)) {
                            logWriter.println("File ZIP '" + ZIP_FILE + "' tidak ditemukan.");
                            System.out.println("File ZIP '" + ZIP_FILE + "' tidak ditemukan.");
                            continue;
                        }

                        Path extractPath = Paths.get(EXTRACT_DIR);
                        if (!Files.exists(extractPath)) {
                            Files.createDirectory(extractPath);
                            logWriter.println("Direktori ekstraksi '" + EXTRACT_DIR + "' dibuat.");
                        }

                        // Panggil Decompressor
                        Decompressor.decompressZipFile(ZIP_FILE, EXTRACT_DIR, logWriter);
                    }

                    long duration = (System.nanoTime() - operationStartTime) / 1_000_000;
                    logWriter.println(operation + " selesai. Durasi: " + duration + " ms");
                    System.out.println(operation + " selesai! Lihat " +
                            (operation.equals("compress") ? ZIP_FILE : EXTRACT_DIR) +
                            " dan " + LOG_FILE + " untuk detail.");
                }
            }

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            if (logWriter != null)
                logWriter.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Input tidak valid. Masukkan angka 0, 1, atau 2.");
            if (logWriter != null)
                logWriter.println("Input tidak valid: " + e.getMessage());
        } finally {
            if (logWriter != null)
                logWriter.close();
            scanner.close();
        }
    }
}
