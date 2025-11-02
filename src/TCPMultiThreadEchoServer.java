import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TCPMultiThreadEchoServer {
    private static final int TELNET_PORT = 8080;


    private static Config config = new ConfigReader().getConfig(); //

    public static void main(String[] args) throws IOException {
        final ServerSocket serverSocket = new ServerSocket(TELNET_PORT); //
        final ExecutorService service = Executors.newFixedThreadPool(3); //
        while (true) {
            final Socket clientSocket = serverSocket.accept(); //
            final InetSocketAddress remote = (InetSocketAddress) clientSocket.getRemoteSocketAddress(); //
            final InetAddress address = remote.getAddress(); //
            final String hostAddress = address.getHostAddress(); //
            System.out.println("connection from port=" + remote.getPort()
                    + " ip=" + hostAddress); //
            if (isAllowed(hostAddress)) { //
                serve(service, clientSocket);
            } else {
                clientSocket.close(); //
                System.out.println("connection from port=" + remote.getPort()
                        + " ip=" + hostAddress + " is refused"); //
            }
        }
    }

    private static boolean isAllowed(String hostAddress) {
        return config.getAllowedIps().stream().anyMatch(hostAddress::matches) //
                &&
                config.getDeniedIps().stream().noneMatch(hostAddress::matches); //
    }

    // BARU: Method untuk memeriksa apakah pesan mengandung keyword sensitif
    private static boolean isContentSensitive(String message) {
        final String lowerCaseMessage = message.toLowerCase();
        // Cek apakah pesan mengandung salah satu keyword sensitif (Blacklisting Konten)
        return config.getSensitiveKeywords().stream()
                .anyMatch(keyword -> lowerCaseMessage.contains(keyword.toLowerCase()));
    }

    private static void serve(ExecutorService service, Socket clientSocket) {
        service.submit(
                () -> {
                    try (final InputStream in = clientSocket.getInputStream();
                         final OutputStream out = clientSocket.getOutputStream();
                         final BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                         final PrintWriter writer = new PrintWriter(out, true)) { // Auto-flush

                        writer.println("SERVER: Koneksi IP diizinkan. Selamat datang di Server DLP. Dilarang mengirim kata kunci sensitif (misalnya. " + String.join(", ", config.getSensitiveKeywords()) + "). Ketik 'exit' untuk keluar.");

                        String line;
                        while ((line = reader.readLine()) != null) {

                            if (line.equalsIgnoreCase("exit")) {
                                writer.println("SERVER: Sampai jumpa!");
                                break;
                            }

                            // FILTER KONTEN: Cek Blacklisting Keyword
                            if (isContentSensitive(line)) {
                                writer.println("!!! PERINGATAN! DETEKSI DATA SENSITIF DITEMUKAN. KONEKSI DIPUTUS. !!!");
                                break; // Putus koneksi
                            }

                            // Pesan aman, lakukan ECHO
                            writer.println("ECHO: " + line);
                        }
                    } catch (IOException e) {
                        // Penanganan saat koneksi terputus
                    } finally {
                        try {
                            clientSocket.close();
                        } catch (IOException ignored) {}
                    }
                }
        );
    }
}