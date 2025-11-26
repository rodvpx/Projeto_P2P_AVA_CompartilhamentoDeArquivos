package arquiteturap2p;

import java.io.*;
import java.net.*;

public class Peer {
    private static volatile boolean running = true;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Uso: java arquiteturap2p.Peer <porta> <username>");
            return;
        }

        int port = Integer.parseInt(args[0]);
        String username = args[1];

        // 1. Inicia Servidor de Chat (Porta X)
        ServerThread server = new ServerThread(port);
        server.start();

        // 2. Inicia Servidor de Arquivos (Porta X + 1)
        FileServerThread fileServer = new FileServerThread(port);
        fileServer.start();

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("\n=== AMBIENTE VIRTUAL DE APRENDIZAGEM P2P ===");
        System.out.println("Comandos:");
        System.out.println("  c <host> <porta>       -> Conectar a um peer");
        System.out.println("  /ofertar <arquivo>     -> Disponibilizar material");
        System.out.println("  /baixar <host> <arquivo> -> Baixar material");
        System.out.println("  e                      -> Sair");
        System.out.println("============================================");

        while (running) {
            String msg = br.readLine();

            if (msg == null || msg.equals("e")) {
                System.out.println("*** PEER SAINDO DA REDE ***");
                running = false;
                server.shutdown();
                PeerManager.shutdownAll(); // Garante limpeza das threads
                System.exit(0);
            }
            // Conectar ao chat
            else if (msg.startsWith("c ")) {
                String[] parts = msg.split(" ");
                for (int i = 1; i < parts.length; i += 2) {
                    String host = parts[i];
                    int peerPort = Integer.parseInt(parts[i + 1]);
                    Socket socket = new Socket(host, peerPort);
                    PeerThread pt = new PeerThread(socket, username);
                    pt.start();
                    PeerManager.addThread(pt); // Adiciona ao gerenciador
                }
            }
            // COMANDO: Ofertar Arquivo
            else if (msg.startsWith("/ofertar ")) {
                String fileName = msg.substring(9).trim();
                File f = new File(fileName);
                if(f.exists()) {
                    // Avisa no chat que o arquivo existe
                    String anuncio = "[MATERIAL] Disponível: " + fileName +
                            " (Para baixar: /baixar localhost " + fileName + ")";
                    server.broadcast(username, anuncio);
                    System.out.println("Material ofertado: " + fileName);
                } else {
                    System.out.println("Erro: Arquivo não encontrado na pasta local.");
                }
            }
            // COMANDO: Baixar Arquivo
            else if (msg.startsWith("/baixar ")) {
                String[] parts = msg.split(" ");
                if(parts.length >= 3) {
                    String targetHost = parts[1];
                    String fileName = parts[2];

                    System.out.print("Informe a porta de CHAT do peer (ex: 5000): ");
                    try {
                        String portStr = br.readLine();
                        if (portStr != null && !portStr.isEmpty()) {
                            int basePort = Integer.parseInt(portStr);
                            // Calcula a porta de arquivo (Base + 1) e inicia download
                            downloadFile(targetHost, basePort + 1, fileName);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Porta inválida.");
                    }
                } else {
                    System.out.println("Uso: /baixar <host> <arquivo>");
                }
            }
            // Mensagem normal de Chat
            else {
                server.broadcast(username, msg);
            }
        }
    }

    // Cliente de Arquivos (Downloader)
    private static void downloadFile(String host, int filePort, String fileName) {
        new Thread(() -> {
            try (Socket socket = new Socket(host, filePort);
                 DataInputStream dis = new DataInputStream(socket.getInputStream());
                 DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

                System.out.println(">> Iniciando download de: " + fileName);

                // 1. Envia nome do arquivo desejado
                dos.writeUTF(fileName);

                // 2. Recebe tamanho
                long size = dis.readLong();
                if (size == -1) {
                    System.out.println(">> Erro: O peer não possui esse arquivo.");
                    return;
                }

                // 3. Salva arquivo (com prefixo para evitar sobrescrever o original no teste local)
                String outputName = "baixado_" + fileName;
                try (FileOutputStream fos = new FileOutputStream(outputName)) {
                    byte[] buffer = new byte[4096];
                    int read;
                    long totalRead = 0;
                    while (totalRead < size && (read = dis.read(buffer)) != -1) {
                        fos.write(buffer, 0, read);
                        totalRead += read;
                    }
                }
                System.out.println(">> Download CONCLUÍDO: " + outputName);

            } catch (IOException e) {
                System.out.println(">> Falha na conexão de download: " + e.getMessage());
            }
        }).start();
    }

    public static boolean isRunning() {
        return running;
    }
}